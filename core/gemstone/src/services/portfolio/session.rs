use primitives::currency::Currency;
use primitives::{ChartPeriod, PortfolioData, WalletId};

use super::rules;
use crate::models::list::GemListRow;
use crate::models::state::{GemLoad, GemLoadState};
use crate::services::chart::{GemChartData, GemChartZoom, rules as chart_rules};
use crate::services::error::GemServiceError;

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPortfolioRequest {
    pub wallet_id: Option<WalletId>,
    pub period: ChartPeriod,
    pub currency: Currency,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPortfolioLoad {
    pub period: ChartPeriod,
    pub periods: Vec<ChartPeriod>,
    pub state: GemLoadState,
    pub data: Option<PortfolioData>,
}

impl GemPortfolioLoad {
    fn loading(period: ChartPeriod) -> Self {
        Self {
            period,
            periods: rules::wallet_periods(),
            state: GemLoadState::Loading,
            data: None,
        }
    }

    fn reloading(&self, period: ChartPeriod) -> Self {
        Self {
            periods: self.periods.clone(),
            ..Self::loading(period)
        }
    }

    fn received(&self, period: ChartPeriod, state: GemLoadState, data: Option<PortfolioData>) -> Self {
        let shown = GemLoad {
            state: self.state.clone(),
            value: self.data.clone(),
        }
        .data(state.into_result(data));
        Self {
            period,
            periods: match shown.value.as_ref().map(|data| data.available_periods.clone()) {
                Some(periods) if !periods.is_empty() => periods,
                _ => self.periods.clone(),
            },
            state: shown.state,
            data: shown.value,
        }
    }
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPortfolioResult {
    pub request: GemPortfolioRequest,
    pub state: GemLoadState,
    pub data: Option<PortfolioData>,
}

#[derive(Debug, Clone, PartialEq, uniffi::Enum)]
#[allow(clippy::large_enum_variant)]
pub enum GemPortfolioPhase {
    Loading,
    Data { chart: GemChartData },
    NoData,
    Failed { error: GemServiceError },
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPortfolioViewState {
    pub period: ChartPeriod,
    pub periods: Vec<ChartPeriod>,
    pub currency: Currency,
    pub phase: GemPortfolioPhase,
    pub statistics: Vec<GemListRow>,
    pub is_refreshing: bool,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPortfolioSession {
    pub wallet_id: Option<WalletId>,
    pub currency: Currency,
    pub period: ChartPeriod,
    pub wallet: GemPortfolioLoad,
    pub is_refreshing: bool,
    pub zoom: GemChartZoom,
}

#[uniffi::export]
impl GemPortfolioSession {
    pub fn on_zoom(&self, magnification: f64, anchor: f64) -> Self {
        Self {
            zoom: self.zoom.magnified(magnification, anchor, self.points()),
            ..self.clone()
        }
    }

    pub fn on_pan(&self, fraction: f64) -> Self {
        Self {
            zoom: self.zoom.panned(fraction, self.points()),
            ..self.clone()
        }
    }

    pub fn on_select_period(&self, period: ChartPeriod) -> Self {
        if period == self.period {
            return self.clone();
        }
        Self {
            period,
            wallet: self.wallet.reloading(period),
            zoom: GemChartZoom::default(),
            ..self.clone()
        }
    }

    pub fn on_select_wallet(&self, wallet_id: WalletId, currency: Currency) -> Self {
        if self.wallet_id.as_ref() == Some(&wallet_id) && currency == self.currency {
            return self.clone();
        }
        Self::new(Some(wallet_id), currency, self.period)
    }

    pub fn on_result(&self, result: GemPortfolioResult) -> Self {
        if !self.accepts(&result.request) {
            return self.clone();
        }
        let wallet = self.wallet.received(result.request.period, result.state, result.data);
        Self {
            wallet,
            is_refreshing: false,
            ..self.clone()
        }
        .settled()
    }

    pub fn on_refresh(&self) -> Self {
        Self { is_refreshing: true, ..self.clone() }
    }

    pub fn request(&self) -> GemPortfolioRequest {
        GemPortfolioRequest {
            wallet_id: self.wallet_id.clone(),
            period: self.period,
            currency: self.currency.clone(),
        }
    }

    pub fn needs_load(&self) -> bool {
        if self.wallet_id.is_none() {
            return false;
        }
        let load = &self.wallet;
        self.is_refreshing || load.state == GemLoadState::Loading || load.period != self.period
    }

    pub fn view_state(&self) -> GemPortfolioViewState {
        let load = &self.wallet;
        let currency = self.currency.clone();
        GemPortfolioViewState {
            period: self.period,
            periods: load.periods.clone(),
            statistics: rules::statistic_rows(load.data.as_ref().map(|data| data.statistics.clone()).unwrap_or_default(), currency.clone()),
            phase: self.phase(load),
            is_refreshing: self.is_refreshing,
            currency,
        }
    }
}

impl GemPortfolioSession {
    pub fn new(wallet_id: Option<WalletId>, currency: Currency, period: ChartPeriod) -> Self {
        Self {
            wallet_id,
            currency,
            period,
            wallet: GemPortfolioLoad::loading(period),
            is_refreshing: false,
            zoom: GemChartZoom::default(),
        }
    }

    fn settled(self) -> Self {
        match rules::fallback_period(self.period, &self.wallet.periods) {
            Some(period) => self.on_select_period(period),
            None => self,
        }
    }

    fn accepts(&self, request: &GemPortfolioRequest) -> bool {
        request.wallet_id == self.wallet_id && request.currency == self.currency && request.period == self.period
    }

    fn points(&self) -> usize {
        self.wallet.data.as_ref().and_then(|data| self.chart(data)).map_or(0, |chart| chart.values.len())
    }

    fn chart(&self, data: &PortfolioData) -> Option<GemChartData> {
        rules::portfolio_chart_data(data, self.period, self.currency.clone())
    }

    fn phase(&self, load: &GemPortfolioLoad) -> GemPortfolioPhase {
        match (&load.state, &load.data) {
            (GemLoadState::Loading, _) => GemPortfolioPhase::Loading,
            (_, Some(data)) => match self.chart(data) {
                Some(chart) => GemPortfolioPhase::Data {
                    chart: chart_rules::zoomed_chart(chart, self.zoom),
                },
                None => GemPortfolioPhase::NoData,
            },
            (GemLoadState::Error { error: GemServiceError::Offline }, None) => GemPortfolioPhase::Failed { error: GemServiceError::Offline },
            (GemLoadState::Error { .. }, None) => GemPortfolioPhase::NoData,
            (GemLoadState::NoData | GemLoadState::Data, None) => GemPortfolioPhase::NoData,
        }
    }
}

#[uniffi::export]
pub fn portfolio_session() -> GemPortfolioSession {
    GemPortfolioSession::new(None, Currency::USD, ChartPeriod::All)
}

#[cfg(test)]
mod tests {
    use primitives::{ChartDateValue, ChartValuePercentage, PortfolioChartData, PortfolioChartType, PortfolioStatistic};

    use super::*;

    fn session() -> GemPortfolioSession {
        portfolio_session().on_select_wallet(WalletId::Multicoin("0x1".to_string()), Currency::USD)
    }

    fn loaded(request: GemPortfolioRequest, data: PortfolioData) -> GemPortfolioResult {
        GemPortfolioResult {
            request,
            state: GemLoadState::Data,
            data: Some(data),
        }
    }

    fn failed(request: GemPortfolioRequest, error: GemServiceError) -> GemPortfolioResult {
        GemPortfolioResult {
            request,
            state: GemLoadState::Error { error },
            data: None,
        }
    }

    fn data(periods: Vec<ChartPeriod>) -> PortfolioData {
        PortfolioData {
            charts: vec![PortfolioChartData {
                chart_type: PortfolioChartType::Value,
                values: vec![ChartDateValue::mock(0, 1.0), ChartDateValue::mock(1, 2.0)],
            }],
            statistics: vec![PortfolioStatistic::AllTimeHigh {
                value: ChartValuePercentage {
                    date: primitives::DateTime::UNIX_EPOCH,
                    value: 10.0,
                    percentage: 0.0,
                },
            }],
            available_periods: periods,
        }
    }

    #[test]
    fn test_a_result_for_another_selection_never_reaches_the_screen() {
        let selected = session().on_select_period(ChartPeriod::Week);
        let stale = GemPortfolioRequest {
            wallet_id: selected.wallet_id.clone(),
            period: ChartPeriod::All,
            currency: Currency::USD,
        };

        assert_eq!(selected.on_result(loaded(stale, data(vec![ChartPeriod::Week]))), selected, "the period moved on before the answer arrived");
        assert_eq!(
            selected.on_result(failed(
                GemPortfolioRequest {
                    currency: Currency::EUR,
                    ..selected.request()
                },
                GemServiceError::Core { msg: "offline".to_string() }
            )),
            selected,
            "another currency's failure is not this one's"
        );
        assert_eq!(
            selected.on_result(loaded(
                GemPortfolioRequest {
                    wallet_id: Some(WalletId::Multicoin("0x2".to_string())),
                    ..selected.request()
                },
                data(vec![ChartPeriod::Week])
            )),
            selected,
            "another wallet's portfolio is not this wallet's"
        );
    }

    #[test]
    fn test_on_pan() {
        let session = session();
        let charts = vec![PortfolioChartData {
            chart_type: PortfolioChartType::Value,
            values: ChartDateValue::mock_series(140),
        }];
        let shown = session.on_result(loaded(session.request(), PortfolioData { charts, ..data(vec![ChartPeriod::All]) }));

        assert_eq!(shown.on_zoom(4.0, 1.0).on_pan(0.4).zoom, GemChartZoom { scale: 4.0, offset: 0.1 });
    }

    #[test]
    fn test_on_zoom() {
        let session = session();
        let charts = vec![PortfolioChartData {
            chart_type: PortfolioChartType::Value,
            values: ChartDateValue::mock_series(140),
        }];
        let portfolio = PortfolioData { charts, ..data(vec![ChartPeriod::All]) };
        let zoomed = session.on_result(loaded(session.request(), portfolio.clone())).on_zoom(100.0, 1.0);

        assert_eq!(zoomed.zoom, GemChartZoom { scale: 10.0, offset: 0.0 }, "the session clamps against the chart it shows");
        assert_eq!(session.on_zoom(4.0, 1.0).zoom, GemChartZoom::default(), "nothing loaded, nothing to zoom");
        assert_eq!(zoomed.on_refresh().on_result(loaded(zoomed.request(), portfolio)).zoom, zoomed.zoom, "a refresh keeps the zoom");
    }

    #[test]
    fn test_a_period_the_portfolio_does_not_offer_falls_back_to_the_first_one() {
        let session = session();
        let shown = session.on_result(loaded(session.request(), data(vec![ChartPeriod::Day, ChartPeriod::Week])));

        assert_eq!(shown.period, ChartPeriod::Day);
        assert!(shown.needs_load(), "the fallback period has nothing shown yet");
        assert_eq!(shown.view_state().periods, vec![ChartPeriod::Day, ChartPeriod::Week]);
    }

    #[test]
    fn test_a_failure_after_a_load_keeps_the_portfolio_on_screen() {
        let session = session();
        let error = GemServiceError::Offline;
        let shown = session.on_result(loaded(session.request(), data(vec![ChartPeriod::All])));

        assert!(matches!(session.on_result(failed(session.request(), error.clone())).view_state().phase, GemPortfolioPhase::Failed { .. }));
        assert!(!matches!(shown.on_result(failed(shown.request(), error)).view_state().phase, GemPortfolioPhase::Failed { .. }));
        assert_eq!(
            session.on_result(failed(session.request(), GemServiceError::Api { msg: "Not found".to_string() })).view_state().phase,
            GemPortfolioPhase::NoData,
            "server text never reaches the chart; only being offline is an error"
        );
    }

    #[test]
    fn test_a_refresh_asks_again_and_stops_when_the_answer_lands() {
        let session = session();
        let shown = session.on_result(loaded(session.request(), data(vec![ChartPeriod::All])));
        let refreshing = shown.on_refresh();

        assert!(refreshing.needs_load());
        assert!(refreshing.view_state().is_refreshing);
        assert!(!refreshing.on_result(loaded(refreshing.request(), data(vec![ChartPeriod::All]))).view_state().is_refreshing);
        assert!(
            !refreshing.on_result(failed(refreshing.request(), GemServiceError::Core { msg: "offline".to_string() })).view_state().is_refreshing,
            "a failed refresh stops the spinner too"
        );
    }

    #[test]
    fn test_a_failed_load_waits_for_a_refresh() {
        let session = session();
        let failed = session.on_result(failed(session.request(), GemServiceError::Offline));

        assert!(!failed.needs_load(), "a failed load is not asked again on its own");
        assert!(failed.on_refresh().needs_load(), "a refresh asks again after a failed load");
    }

    #[test]
    fn test_a_wallet_change_starts_over_and_reselecting_the_same_wallet_does_not() {
        let session = session();
        let shown = session.on_result(loaded(session.request(), data(vec![ChartPeriod::All])));

        assert_eq!(shown.on_select_wallet(shown.wallet_id.clone().unwrap(), Currency::USD), shown);
        assert!(!portfolio_session().needs_load(), "there is nothing to load before a wallet is known");
        let switched = shown.on_select_wallet(WalletId::Multicoin("0x2".to_string()), Currency::USD);
        assert!(switched.needs_load());
        assert_eq!(switched.view_state().phase, GemPortfolioPhase::Loading);
    }
}

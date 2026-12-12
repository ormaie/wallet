use primitives::{AssetData, ChartPeriod, ChartValuePercentage, Currency, PortfolioAsset, PortfolioAssets, PortfolioChartData, PortfolioChartType, PortfolioData, PortfolioStatistic};

use super::model::GemPortfolioValues;
use crate::formatted_number::GemFormattedNumber;
use crate::models::list::{GemListRow, GemListRowTitle};
use crate::percentage::GemPercentageStyle;
use crate::precision::GemCurrencyStyle;
use crate::services::balance::model::GemAssetBalance;
use crate::services::chart::GemChartData;
use crate::services::chart::rules::{change_chart_data, converted_values};

pub fn portfolio_asset(data: &AssetData) -> PortfolioAsset {
    PortfolioAsset {
        asset_id: data.asset.id.clone(),
        value: GemAssetBalance::from(data).total(),
    }
}

pub fn converted_portfolio(portfolio: PortfolioAssets, rate: f64) -> GemPortfolioValues {
    GemPortfolioValues {
        values: converted_values(portfolio.values, rate),
        all_time_high: portfolio.all_time_high.map(|value| converted_percentage(value, rate)),
        all_time_low: portfolio.all_time_low.map(|value| converted_percentage(value, rate)),
    }
}

fn converted_percentage(value: ChartValuePercentage, rate: f64) -> ChartValuePercentage {
    ChartValuePercentage {
        date: value.date,
        value: (value.value as f64 * rate) as f32,
        percentage: value.percentage,
    }
}

pub fn fallback_period(period: ChartPeriod, offered: &[ChartPeriod]) -> Option<ChartPeriod> {
    match offered.is_empty() || offered.contains(&period) {
        true => None,
        false => offered.first().copied(),
    }
}

pub fn wallet_periods() -> Vec<ChartPeriod> {
    vec![ChartPeriod::Day, ChartPeriod::Week, ChartPeriod::Month, ChartPeriod::Year, ChartPeriod::All]
}

pub fn portfolio_chart_data(data: &PortfolioData, period: ChartPeriod, currency: Currency) -> Option<GemChartData> {
    let chart = data.charts.iter().find(|chart| chart.chart_type == PortfolioChartType::Value)?;
    change_chart_data(chart.values.clone(), true, period, currency)
}

pub fn statistic_rows(statistics: Vec<PortfolioStatistic>, currency: Currency) -> Vec<GemListRow> {
    statistics
        .into_iter()
        .filter_map(|statistic| match statistic {
            PortfolioStatistic::AllTimeHigh { value } => Some(all_time_row(GemListRowTitle::AllTimeHigh, value, currency.clone())),
            PortfolioStatistic::AllTimeLow { value } => Some(all_time_row(GemListRowTitle::AllTimeLow, value, currency.clone())),
            PortfolioStatistic::UnrealizedPnl { .. } | PortfolioStatistic::AllTimePnl { .. } | PortfolioStatistic::AccountLeverage { .. } | PortfolioStatistic::Volume { .. } | PortfolioStatistic::MarginUsage { .. } => None,
        })
        .collect()
}

fn all_time_row(title: GemListRowTitle, value: ChartValuePercentage, currency: Currency) -> GemListRow {
    GemListRow::AllTime {
        title,
        value: GemFormattedNumber::currency(value.value as f64, currency, GemCurrencyStyle::Currency),
        date: value.date,
        change: GemFormattedNumber::percentage(value.percentage as f64, GemPercentageStyle::Signed),
    }
}

pub fn wallet_portfolio_data(values: GemPortfolioValues) -> PortfolioData {
    let statistics = [
        values.all_time_high.map(|value| PortfolioStatistic::AllTimeHigh { value }),
        values.all_time_low.map(|value| PortfolioStatistic::AllTimeLow { value }),
    ]
    .into_iter()
    .flatten()
    .collect();

    PortfolioData {
        charts: vec![PortfolioChartData {
            chart_type: PortfolioChartType::Value,
            values: values.values,
        }],
        statistics,
        available_periods: wallet_periods(),
    }
}

#[cfg(test)]
mod tests {
    use primitives::{Asset, Balance, ChartDateValue, ChartValue, DateTime};

    use super::*;

    #[test]
    fn test_the_portfolio_value_is_the_balance_total_core_already_owns() {
        let data = AssetData::mock(
            Asset::mock_eth(),
            Balance {
                staked: 20u32.into(),
                reserved: 7u32.into(),
                ..Balance::coin_balance(100u32.into())
            },
        );

        assert_eq!(portfolio_asset(&data).value, GemAssetBalance::from(&data).total());
        assert_eq!(portfolio_asset(&data).value, 120u32.into(), "a reserved balance is not part of the total");
    }

    #[test]
    fn test_wallet_portfolio_uses_rated_values_and_extremes() {
        let value = ChartValuePercentage {
            date: DateTime::UNIX_EPOCH,
            value: 99.0,
            percentage: 10.0,
        };
        let data = wallet_portfolio_data(GemPortfolioValues {
            values: vec![
                ChartDateValue { date: DateTime::UNIX_EPOCH, value: 89.0 },
                ChartDateValue {
                    date: DateTime::from_timestamp(1),
                    value: 99.0,
                },
            ],
            all_time_high: Some(value.clone()),
            all_time_low: Some(value),
        });
        let chart = portfolio_chart_data(&data, ChartPeriod::All, Currency::EUR).expect("wallet chart");
        assert_eq!(chart.values.len(), 2);
        let rows = statistic_rows(data.statistics, Currency::EUR);
        assert!(matches!(
            rows.as_slice(),
            [GemListRow::AllTime { title: GemListRowTitle::AllTimeHigh, .. }, GemListRow::AllTime { title: GemListRowTitle::AllTimeLow, .. },]
        ));
    }

    #[test]
    fn test_portfolio_chart_data_without_a_chart_has_no_series() {
        let data = PortfolioData {
            charts: vec![],
            statistics: vec![],
            available_periods: wallet_periods(),
        };
        assert_eq!(portfolio_chart_data(&data, ChartPeriod::All, Currency::USD), None);
    }

    #[test]
    fn test_converted_portfolio_applies_rate_to_values_and_extremes() {
        let portfolio = PortfolioAssets {
            total_value: 10.0,
            values: vec![ChartValue { timestamp: 2, value: 2.0 }, ChartValue { timestamp: 1, value: 1.0 }],
            all_time_high: Some(ChartValuePercentage {
                value: 4.0,
                percentage: 10.0,
                ..ChartValuePercentage::mock()
            }),
            all_time_low: None,
            allocation: vec![],
        };
        let converted = converted_portfolio(portfolio, 2.0);
        assert_eq!(converted.values.iter().map(|value| value.value).collect::<Vec<_>>(), vec![2.0, 4.0]);
        let high = converted.all_time_high.unwrap();
        assert_eq!(high.value, 8.0);
        assert_eq!(high.percentage, 10.0);
        assert!(converted.all_time_low.is_none());
    }
}

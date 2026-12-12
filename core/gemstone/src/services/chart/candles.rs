use std::ops::RangeInclusive;
use std::time::Duration;

use primitives::chart::ChartCandleStick;
use primitives::{ChartCandleStickVecExt, ChartPeriod, Currency, DAY, DateTime, HOUR, MINUTE, MONTH, PriceChangeCalculator, WEEK};

use super::model::{GemChartDateStyle, GemChartHeader, GemChartSelection};
use super::rules::{RIGHT_PADDING, date_style, fraction_of, nearest_index};
use super::zoom::MIN_VISIBLE_POINTS;
use super::{GemChartZoom, candlestick_header};
use crate::formatted_number::{GemFormattedNumber, GemValueTone, value_tone};
use crate::percentage::GemPercentageStyle;

const CANDLE_BODY_FRACTION: f64 = 0.7;
const LONE_CANDLE_INTERVAL: Duration = MINUTE;
const X_TICK_COUNT: usize = 4;
const X_TICK_INSET_FRACTION: f64 = 0.1;
const X_TICK_YEAR: Duration = DAY.saturating_mul(360);
const X_TICK_STEPS: [Duration; 23] = [
    MINUTE,
    MINUTE.saturating_mul(2),
    MINUTE.saturating_mul(5),
    MINUTE.saturating_mul(10),
    MINUTE.saturating_mul(15),
    MINUTE.saturating_mul(30),
    HOUR,
    HOUR.saturating_mul(2),
    HOUR.saturating_mul(3),
    HOUR.saturating_mul(4),
    HOUR.saturating_mul(6),
    HOUR.saturating_mul(8),
    HOUR.saturating_mul(12),
    DAY,
    DAY.saturating_mul(2),
    DAY.saturating_mul(3),
    WEEK,
    WEEK.saturating_mul(2),
    WEEK.saturating_mul(4),
    WEEK.saturating_mul(8),
    WEEK.saturating_mul(13),
    WEEK.saturating_mul(26),
    WEEK.saturating_mul(52),
];
const X_TICK_STEP_MONTHS: [u32; 6] = [1, 2, 3, 6, 12, 24];

pub fn candle_chart(candles: &[ChartCandleStick], period: ChartPeriod, price_decimals: usize, currency: Currency, zoom: GemChartZoom, utc_offset_seconds: i32) -> Option<GemCandleChart> {
    let (first, last) = (candles.first()?, candles.last()?);
    let interval = candles.interval().unwrap_or(LONE_CANDLE_INTERVAL);
    let earliest = first.date.min(last.date - interval * (MIN_VISIBLE_POINTS as u32 - 1));
    let zoom = zoom.clamped(candles.len());
    let (window_start, window_end) = zoom.window(earliest, last.date).into_inner();
    let start = window_start - interval / 2;
    let end = window_end + fraction_of(window_end - window_start, RIGHT_PADDING).max(interval / 2);
    let from = candles.partition_point(|candle| candle.date <= window_start - interval);
    let to = candles.partition_point(|candle| candle.date < end + interval / 2).max(from + 1);
    let visible = &candles[from..to];
    Some(GemCandleChart {
        candles: visible.to_vec(),
        layout: chart_layout(visible, last, price_decimals),
        header: candlestick_header(first.close, last.close, price_decimals, &currency),
        date_style: date_style(period),
        base: first.close,
        price_decimals,
        currency,
        start,
        end,
        body_width: interval.as_secs_f64() * CANDLE_BODY_FRACTION / (end - start).as_secs_f64(),
        x_ticks: x_ticks(visible, start..=end, interval, utc_offset_seconds),
        is_zoomed: zoom.is_zoomed(),
    })
}
fn x_ticks(candles: &[ChartCandleStick], window: RangeInclusive<DateTime>, interval: Duration, utc_offset_seconds: i32) -> Vec<GemCandleTick> {
    let (start, end) = window.into_inner();
    let label_range = (start + fraction_of(end - start, X_TICK_INSET_FRACTION))..=(end - interval / 2);
    let (candles_per_step, step) = tick_step(*label_range.end() - *label_range.start(), interval);
    let previous = std::iter::once(None).chain(candles.iter().map(Some));
    let dates: Vec<DateTime> = candles
        .iter()
        .zip(previous)
        .filter(|(candle, previous)| {
            let number = candle_number(candle.date, utc_offset_seconds, interval);
            let previous_number = previous.map_or(number - 1, |previous| candle_number(previous.date, utc_offset_seconds, interval));
            label_range.contains(&candle.date) && previous_number.div_euclid(i64::from(candles_per_step)) != number.div_euclid(i64::from(candles_per_step))
        })
        .map(|(candle, _)| candle.date)
        .collect();
    let format = tick_format(end - start, step);
    let is_multi_day = match candles {
        [first, .., last] => last.date - first.date > DAY,
        _ => false,
    };
    dates
        .iter()
        .map(|date| GemCandleTick {
            date: *date,
            format: match format {
                GemCandleTickFormat::Time if is_multi_day && is_day_start(*date, &dates, utc_offset_seconds) => GemCandleTickFormat::Day,
                format => format,
            },
        })
        .collect()
}

fn tick_step(span: Duration, interval: Duration) -> (u32, Duration) {
    let (unit, ladder): (Duration, Vec<u32>) = match is_monthly(interval) {
        true => (MONTH, X_TICK_STEP_MONTHS.to_vec()),
        false => (
            interval,
            X_TICK_STEPS
                .into_iter()
                .filter(|step| step.as_secs() % interval.as_secs() == 0)
                .map(|step| (step.as_secs() / interval.as_secs()) as u32)
                .collect(),
        ),
    };
    let fits = |count: &u32| unit * (*count * X_TICK_COUNT as u32) > span;
    let candles_per_step = ladder.into_iter().find(fits).unwrap_or((span.as_secs() / (unit.as_secs() * X_TICK_COUNT as u64)) as u32 + 1);
    (candles_per_step, unit * candles_per_step)
}

fn candle_number(date: DateTime, utc_offset_seconds: i32, interval: Duration) -> i64 {
    let local = date.to_local(utc_offset_seconds);
    match is_monthly(interval) {
        true => {
            let (year, month, _) = local.date();
            i64::from(year) * 12 + i64::from(month - 1)
        }
        false => local.timestamp().div_euclid(interval.as_secs() as i64),
    }
}

fn is_monthly(interval: Duration) -> bool {
    interval > WEEK
}

fn tick_format(span: Duration, step: Duration) -> GemCandleTickFormat {
    if span >= X_TICK_YEAR {
        GemCandleTickFormat::MonthYear
    } else if step >= DAY {
        GemCandleTickFormat::Day
    } else {
        GemCandleTickFormat::Time
    }
}

fn is_day_start(date: DateTime, ticks: &[DateTime], utc_offset_seconds: i32) -> bool {
    let local = |date: DateTime| date.to_local(utc_offset_seconds);
    let is_earlier_day = ticks.last().is_some_and(|latest| local(*latest).date() != local(date).date());
    let is_first_of_its_day = ticks.iter().find(|tick| local(**tick).date() == local(date).date()) == Some(&date);
    (is_earlier_day && is_first_of_its_day) || local(date) == local(date).truncated(DAY)
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemCandleLayout {
    pub price_low: f64,
    pub price_high: f64,
    pub levels: Vec<GemFormattedNumber>,
    pub current_price: GemFormattedNumber,
    pub current_tone: GemValueTone,
    pub tones: Vec<GemValueTone>,
    pub volume_high: f64,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, uniffi::Enum)]
pub enum GemCandleTickFormat {
    Time,
    Day,
    MonthYear,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemCandleTick {
    pub date: DateTime,
    pub format: GemCandleTickFormat,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemCandleChart {
    pub candles: Vec<ChartCandleStick>,
    pub layout: GemCandleLayout,
    pub header: GemChartHeader,
    pub date_style: GemChartDateStyle,
    pub base: f64,
    pub price_decimals: usize,
    pub currency: Currency,
    pub start: DateTime,
    pub end: DateTime,
    pub body_width: f64,
    pub x_ticks: Vec<GemCandleTick>,
    pub is_zoomed: bool,
}

#[uniffi::export]
impl GemCandleChart {
    pub fn selection(&self, index: usize) -> Option<GemChartSelection> {
        let candle = self.candles.get(index)?;
        Some(GemChartSelection {
            header: candlestick_header(self.base, candle.close, self.price_decimals, &self.currency),
            date: candle.date,
        })
    }

    pub fn tooltip(&self, index: usize) -> Option<GemCandleTooltip> {
        self.candles.get(index).map(|candle| candle_tooltip(candle, self.price_decimals))
    }

    pub fn index_at(&self, fraction: f64) -> Option<usize> {
        nearest_index(self.candles.iter().map(|candle| candle.date), self.start..=self.end, fraction)
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, uniffi::Enum)]
pub enum GemCandleTooltipRow {
    Open,
    High,
    Low,
    Close,
    Change,
    Volume,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemCandleTooltipCell {
    pub row: GemCandleTooltipRow,
    pub value: GemFormattedNumber,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemCandleTooltip {
    pub prices: Vec<GemCandleTooltipCell>,
    pub summary: Vec<GemCandleTooltipCell>,
}

const CHART_RANGE_PADDING_FRACTION: f64 = 0.05;
const CHART_RANGE_FLOOR_FRACTION: f64 = 0.95;
const CHART_CURRENT_PRICE_CLEARANCE_FRACTION: f64 = 0.08;
const CHART_MINIMUM_SPAN_FRACTION: f64 = 0.001;
const CHART_MINIMUM_SPAN: f64 = 1e-9;
const CHART_LEVEL_COUNT: usize = 4;
fn chart_layout(candles: &[ChartCandleStick], current: &ChartCandleStick, price_decimals: usize) -> GemCandleLayout {
    let candle_low = candles.iter().map(|candle| candle.low).reduce(f64::min).unwrap_or(0.0);
    let candle_high = candles.iter().map(|candle| candle.high).reduce(f64::max).unwrap_or(1.0);
    let span = (candle_high - candle_low).max(candle_high.abs() * CHART_MINIMUM_SPAN_FRACTION + CHART_MINIMUM_SPAN);
    let padding = span * CHART_RANGE_PADDING_FRACTION;
    let price_low = if candle_low > 0.0 {
        (candle_low - padding).max(candle_low * CHART_RANGE_FLOOR_FRACTION)
    } else {
        candle_low - padding
    };
    let price_high = candle_high + padding;
    GemCandleLayout {
        price_low,
        price_high,
        levels: chart_levels(price_low, price_high, current.close, price_decimals),
        current_price: GemFormattedNumber::plain(current.close, price_decimals),
        current_tone: value_tone(current.close - current.open),
        tones: candles.iter().map(|candle| value_tone(candle.close - candle.open)).collect(),
        volume_high: candles.iter().map(|candle| candle.volume).fold(0.0, f64::max),
    }
}

fn chart_levels(price_low: f64, price_high: f64, current_price: f64, price_decimals: usize) -> Vec<GemFormattedNumber> {
    let span = price_high - price_low;
    let padding = span * CHART_RANGE_PADDING_FRACTION / (1.0 + 2.0 * CHART_RANGE_PADDING_FRACTION);
    let clearance = span * CHART_CURRENT_PRICE_CLEARANCE_FRACTION;
    (0..CHART_LEVEL_COUNT)
        .map(|index| price_low + padding + (span - 2.0 * padding) * index as f64 / (CHART_LEVEL_COUNT - 1) as f64)
        .filter(|level| (level - current_price).abs() >= clearance)
        .map(|level| GemFormattedNumber::plain(level, price_decimals))
        .collect()
}
fn candle_tooltip(candle: &ChartCandleStick, price_decimals: usize) -> GemCandleTooltip {
    GemCandleTooltip {
        prices: vec![
            tooltip_cell(GemCandleTooltipRow::Open, GemFormattedNumber::plain(candle.open, price_decimals)),
            tooltip_cell(GemCandleTooltipRow::High, GemFormattedNumber::plain(candle.high, price_decimals)),
            tooltip_cell(GemCandleTooltipRow::Low, GemFormattedNumber::plain(candle.low, price_decimals)),
            tooltip_cell(GemCandleTooltipRow::Close, GemFormattedNumber::plain(candle.close, price_decimals)),
        ],
        summary: vec![
            tooltip_cell(
                GemCandleTooltipRow::Change,
                GemFormattedNumber::percentage(PriceChangeCalculator::percentage(candle.open, candle.close), GemPercentageStyle::Signed),
            ),
            tooltip_cell(GemCandleTooltipRow::Volume, GemFormattedNumber::usd_abbreviated(candle.volume * candle.close)),
        ]
        .into_iter()
        .filter(|cell| cell.row != GemCandleTooltipRow::Volume || candle.volume > 0.0)
        .collect(),
    }
}

fn tooltip_cell(row: GemCandleTooltipRow, value: GemFormattedNumber) -> GemCandleTooltipCell {
    GemCandleTooltipCell { row, value }
}

#[cfg(test)]
mod tests {
    use super::*;
    use primitives::DurationExt;

    #[test]
    fn test_candle_chart() {
        let at = DateTime::from_timestamp;
        let candles = ChartCandleStick::mock_series(DateTime::UNIX_EPOCH, MINUTE, 40);
        let chart = |candles: &[ChartCandleStick], scale: f64, offset: f64| candle_chart(candles, ChartPeriod::Hour, 2, Currency::USD, GemChartZoom { scale, offset }, 0).unwrap();
        let whole = chart(&candles, 1.0, 0.0);
        let zoomed = chart(&candles, 2.0, 0.0);
        let panned = chart(&candles, 2.0, 0.25);
        let lone = chart(&candles[..1], 1.0, 0.0);

        assert_eq!((whole.start, whole.end, whole.body_width), (at(-30), DateTime::from_timestamp_millis(2_386_800), 60_000.0 * 0.7 / 2_416_800.0));
        assert_eq!((zoomed.start, zoomed.end, zoomed.candles.len()), (at(1140), at(2370), 21), "the candle straddling the left edge stays drawn");
        assert_eq!(zoomed.layout, chart_layout(&candles[19..], &candles[39], 2), "the price axis fits the candles on screen");
        assert_eq!(chart(&candles, 100.0, 0.0).candles, candles[25..], "a pinch stops with fourteen candles on screen");
        assert_eq!(
            (whole.is_zoomed, zoomed.is_zoomed, chart(&candles[..10], 2.0, 0.0).is_zoomed),
            (false, true, false),
            "a market with fewer than fourteen candles never zooms"
        );
        assert_eq!((panned.start, panned.end), (at(555), at(1785)));
        assert_eq!(panned.index_at(0.0), Some(1), "a candle whose middle is off the plot is never picked");
        assert_eq!(
            panned.selection(0).map(|selection| selection.header),
            Some(candlestick_header(candles[0].close, candles[9].close, 2, &Currency::USD)),
            "a selection is measured from the period's first close"
        );
        assert_eq!((lone.start, lone.end, lone.body_width), (at(-810), at(30), 0.05), "a lone candle is drawn at the fourteen-candle width");
        assert_eq!(candle_chart(&[], ChartPeriod::Hour, 2, Currency::USD, GemChartZoom::default(), 0), None);
    }

    #[test]
    fn test_x_ticks() {
        use GemCandleTickFormat::{Day, MonthYear, Time};
        let at = |date: &str| DateTime::parse_rfc3339(date).unwrap();
        let axis = |candles: &[ChartCandleStick], zoom: GemChartZoom, utc_offset_seconds: i32| -> Vec<(DateTime, GemCandleTickFormat)> {
            candle_chart(candles, ChartPeriod::Day, 2, Currency::USD, zoom, utc_offset_seconds)
                .unwrap()
                .x_ticks
                .into_iter()
                .map(|tick| (tick.date, tick.format))
                .collect()
        };
        let monthly: Vec<ChartCandleStick> = (0..14)
            .map(|month| ChartCandleStick::mock(DateTime::from_date(2025 + (7 + month as i32) / 12, (7 + month) % 12 + 1, 7).unwrap().timestamp(), 1.0))
            .collect();
        let whole = GemChartZoom::default();

        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2026-09-23T15:08:00Z"), MINUTE, 61), whole, 0),
            vec![(at("2026-09-23T15:15:00Z"), Time), (at("2026-09-23T15:30:00Z"), Time), (at("2026-09-23T15:45:00Z"), Time), (at("2026-09-23T16:00:00Z"), Time)]
        );
        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2026-09-22T16:30:00Z"), Duration::from_mins(30), 48), whole, 3 * 3_600),
            vec![(at("2026-09-22T21:00:00Z"), Time), (at("2026-09-23T03:00:00Z"), Time), (at("2026-09-23T09:00:00Z"), Time), (at("2026-09-23T15:00:00Z"), Time)],
            "the marks are on the user's own clock"
        );
        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2026-09-22T04:00:00Z"), Duration::from_hours(2), 17), whole, 0),
            vec![(at("2026-09-22T08:00:00Z"), Day), (at("2026-09-22T16:00:00Z"), Time), (at("2026-09-23T00:00:00Z"), Day), (at("2026-09-23T08:00:00Z"), Time)],
            "the first label of an earlier day and a label at midnight name the day"
        );
        assert_eq!(axis(&monthly, whole, 0), vec![(at("2026-01-07T00:00:00Z"), MonthYear), (at("2026-07-07T00:00:00Z"), MonthYear)]);
        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2025-11-17T00:00:00Z"), Duration::days(8), 46), whole, 0),
            vec![
                (at("2026-01-04T00:00:00Z"), MonthYear),
                (at("2026-04-02T00:00:00Z"), MonthYear),
                (at("2026-07-07T00:00:00Z"), MonthYear),
                (at("2026-10-03T00:00:00Z"), MonthYear)
            ],
            "candles shorter than a month label only the first one of each month"
        );
        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2013-03-28T00:00:00Z"), Duration::days(84), 60), whole, 0),
            vec![
                (at("2017-05-18T00:00:00Z"), MonthYear),
                (at("2020-05-14T00:00:00Z"), MonthYear),
                (at("2023-08-03T00:00:00Z"), MonthYear),
                (at("2026-10-22T00:00:00Z"), MonthYear)
            ],
            "candles longer than a month label the first one of each step, even when no candle starts in the step's first month"
        );
        assert_eq!(
            axis(&ChartCandleStick::mock_series(at("2026-09-23T15:08:00Z"), MINUTE, 5), whole, 0),
            vec![(at("2026-09-23T15:10:00Z"), Time)],
            "the first candle on screen is labelled only when it sits on the step grid"
        );
        assert!(
            [0.25, 0.26, 0.27, 0.28]
                .into_iter()
                .all(|offset| axis(&ChartCandleStick::mock_series(at("2026-09-23T15:00:00Z"), MINUTE, 40), GemChartZoom { scale: 2.0, offset }, 0)
                    .iter()
                    .all(|(date, _)| date.timestamp() % 300 == 0)),
            "a pan keeps the step, so the labels slide with their candles"
        );
        for (interval, count) in [
            (MINUTE, 60),
            (Duration::from_mins(30), 48),
            (Duration::from_hours(4), 42),
            (Duration::from_hours(12), 60),
            (WEEK, 260),
            (Duration::days(30), 130),
            (Duration::days(84), 60),
        ] {
            let labels = axis(&ChartCandleStick::mock_series(at("2026-01-05T00:00:00Z"), interval, count), whole, 0).len();
            assert!((2..=X_TICK_COUNT).contains(&labels), "{count} candles of {interval:?} have {labels} labels");
        }
    }

    #[test]
    fn test_chart_layout_pads_the_candle_range() {
        let candles = [ChartCandleStick::mock_range(9.0, 12.0), ChartCandleStick::mock_range(10.0, 13.0)];
        let layout = chart_layout(&candles, &candles[1], 2);

        assert!(layout.price_low < 9.0 && layout.price_low >= 9.0 * CHART_RANGE_FLOOR_FRACTION);
        assert!(layout.price_high > 13.0);
    }

    #[test]
    fn test_chart_levels() {
        let values = |levels: Vec<GemFormattedNumber>| levels.iter().map(|level| (level.value * 1e6).round() / 1e6).collect::<Vec<_>>();

        assert_eq!(values(chart_levels(0.0, 33.0, 40.0, 2)), vec![1.5, 11.5, 21.5, 31.5], "the candles' low and high and the thirds between, inside the padding");
        assert_eq!(values(chart_levels(0.0, 33.0, 31.0, 2)), vec![1.5, 11.5, 21.5], "a level within the current price label's height is left out");
        assert_eq!(values(chart_levels(0.0, 33.0, 12.0, 2)), vec![1.5, 21.5, 31.5]);
        let candles = [ChartCandleStick::mock_range(10.0, 20.0)];
        let layout = chart_layout(&candles, &candles[0], 2);
        assert_eq!(values(layout.levels), vec![10.0, 13.333333, 16.666667], "the layout carries the settled levels so drawing needs no callback into core");
    }

    #[test]
    fn test_chart_layout() {
        let quiet = ChartCandleStick {
            volume: 3.0,
            ..ChartCandleStick::mock_range(9.0, 12.0)
        };
        let busy = ChartCandleStick { volume: 12.0, ..quiet };
        let silent = [ChartCandleStick { volume: 0.0, ..quiet }];

        assert_eq!(chart_layout(&[quiet.clone(), busy, quiet.clone()], &quiet, 2).volume_high, 12.0, "the volume axis reaches the busiest candle");
        assert_eq!(chart_layout(&silent, &silent[0], 2).volume_high, 0.0, "no volume, no bars");
    }

    #[test]
    fn test_chart_layout_colours_each_candle_by_its_move() {
        let rising = ChartCandleStick::mock_range(9.0, 12.0);
        let falling = ChartCandleStick { open: 12.0, close: 9.0, ..rising };
        let flat = ChartCandleStick { open: 10.0, close: 10.0, ..rising };

        let candles = [rising, falling, flat];
        let layout = chart_layout(&candles, &candles[2], 2);

        assert_eq!(layout.tones, vec![GemValueTone::Positive, GemValueTone::Negative, GemValueTone::Neutral]);
    }

    #[test]
    fn test_chart_layout_keeps_a_measurable_range_for_flat_and_negative_series() {
        let flat = [ChartCandleStick::mock_range(100.0, 100.0)];
        let flat = chart_layout(&flat, &flat[0], 2);
        assert!(flat.price_low < flat.price_high);

        let negative = [ChartCandleStick::mock_range(-10.0, -5.0)];
        let negative = chart_layout(&negative, &negative[0], 2);
        assert!(negative.price_low < -10.0);
    }
    #[test]
    fn test_a_candle_tooltip_quotes_volume_in_the_close_price() {
        let candle = ChartCandleStick {
            date: DateTime::now(),
            open: 100.0,
            high: 120.0,
            low: 90.0,
            close: 110.0,
            volume: 2.0,
        };
        let tooltip = candle_tooltip(&candle, 2);

        assert_eq!(
            tooltip.prices.iter().map(|cell| cell.row).collect::<Vec<_>>(),
            vec![GemCandleTooltipRow::Open, GemCandleTooltipRow::High, GemCandleTooltipRow::Low, GemCandleTooltipRow::Close]
        );
        assert_eq!(tooltip.summary.iter().map(|cell| cell.row).collect::<Vec<_>>(), vec![GemCandleTooltipRow::Change, GemCandleTooltipRow::Volume]);
        assert_eq!(tooltip.prices[1].value, GemFormattedNumber::plain(120.0, 2));
        assert_eq!(tooltip.summary[0].value, GemFormattedNumber::percentage(10.0, GemPercentageStyle::Signed));
        assert_eq!(tooltip.summary[1].value, GemFormattedNumber::usd_abbreviated(220.0));

        let flat = candle_tooltip(&ChartCandleStick { open: 0.0, ..candle }, 2);

        assert_eq!(flat.summary[0].value, GemFormattedNumber::percentage(0.0, GemPercentageStyle::Signed), "an open of nothing has no percentage to quote");
    }
}

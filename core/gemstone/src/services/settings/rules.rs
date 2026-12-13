use primitives::{Currency, Release};

use crate::config::public::PublicUrl;
use crate::formatted_number::GemFormattedNumber;
use crate::models::list::{GemGroup, GemListRow, GemListRowIcon, GemListRowTitle, GemRowAction, GemUrlTarget};
use crate::services::currency;
use crate::services::localization::GemLocalizedText;
use crate::services::security::GemLockPeriod;

#[derive(Debug, Clone, PartialEq)]
pub struct PreferencesInput {
    pub currency: Currency,
    pub language: Option<String>,
    pub appearance: String,
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemPickerOption {
    pub value: u8,
    pub label: GemLocalizedText,
}

pub fn leverage_option(value: u8) -> GemPickerOption {
    GemPickerOption {
        value,
        label: GemLocalizedText::Number {
            number: GemFormattedNumber::leverage(value as f64),
        },
    }
}

#[derive(Debug, Clone, PartialEq, Eq, uniffi::Record)]
pub struct GemSecurityInput {
    pub authentication_enabled: bool,
    pub authentication_name: Option<String>,
    pub lock_period: GemLockPeriod,
    pub privacy_cover: bool,
    pub block_screenshots: bool,
}

pub fn preferences_sections(input: PreferencesInput) -> Vec<GemGroup> {
    let link = |title: GemListRowTitle, value: Option<String>, icon: GemListRowIcon, action: GemRowAction| GemListRow::Link { title, value, icon, action };
    vec![GemGroup::untitled(
        [
            Some(link(GemListRowTitle::Currency, Some(currency::rules::currency_text(&input.currency)), GemListRowIcon::Currency, GemRowAction::Currency)),
            input.language.map(|language| link(GemListRowTitle::Language, Some(language), GemListRowIcon::Language, GemRowAction::Language)),
            Some(link(GemListRowTitle::Appearance, Some(input.appearance), GemListRowIcon::Appearance, GemRowAction::Appearance)),
            Some(link(GemListRowTitle::Networks, None, GemListRowIcon::Networks, GemRowAction::Networks)),
            Some(link(GemListRowTitle::Contacts, None, GemListRowIcon::Contacts, GemRowAction::Contacts)),
        ]
        .into_iter()
        .flatten()
        .collect(),
    )]
}

pub fn notifications_sections(push_enabled: bool) -> Vec<GemGroup> {
    vec![
        GemGroup::untitled(vec![GemListRow::toggle(GemListRowTitle::Notifications, GemListRowIcon::None, push_enabled, GemRowAction::PushNotifications)]),
        GemGroup::untitled(vec![GemListRow::Link {
            title: GemListRowTitle::PriceAlerts,
            value: None,
            icon: GemListRowIcon::PriceAlerts,
            action: GemRowAction::PriceAlerts,
        }]),
    ]
}

#[uniffi::export]
pub fn enable_authentication_label(authentication_name: Option<String>) -> GemLocalizedText {
    match authentication_name {
        Some(value) => GemLocalizedText::EnableValue { value },
        None => GemLocalizedText::RowTitle { title: GemListRowTitle::Authentication },
    }
}

pub fn security_sections(input: GemSecurityInput, hide_balance_enabled: bool) -> Vec<GemGroup> {
    let toggle = |title: GemListRowTitle, is_on: bool, action: GemRowAction| GemListRow::toggle(title, GemListRowIcon::None, is_on, action);
    let authentication = [
        Some(GemListRow::Toggle {
            label: enable_authentication_label(input.authentication_name),
            icon: GemListRowIcon::None,
            is_on: input.authentication_enabled,
            action: GemRowAction::Authentication,
        }),
        input.authentication_enabled.then_some(GemListRow::Picker {
            title: GemListRowTitle::LockPeriod,
            value: GemLocalizedText::LockPeriod { period: input.lock_period },
            icon: GemListRowIcon::None,
            action: GemRowAction::LockPeriod,
        }),
    ];
    vec![
        GemGroup::untitled(authentication.into_iter().flatten().collect()),
        GemGroup::untitled(vec![
            toggle(GemListRowTitle::HideBalance, hide_balance_enabled, GemRowAction::HideBalance),
            toggle(GemListRowTitle::PrivacyCover, input.privacy_cover, GemRowAction::PrivacyCover),
            toggle(GemListRowTitle::BlockScreenshots, input.block_screenshots, GemRowAction::BlockScreenshots),
        ]),
    ]
}

#[derive(Debug, Clone, PartialEq, uniffi::Record)]
pub struct GemAboutViewState {
    pub sections: Vec<GemGroup>,
    pub developer_toggle: GemLocalizedText,
}

pub fn about_sections(version: String, build: String, update: Option<Release>) -> Vec<GemGroup> {
    let page = |title: GemListRowTitle, url: PublicUrl| GemListRow::Url {
        title,
        value: None,
        icon: GemListRowIcon::None,
        url: url.url(),
        target: GemUrlTarget::InApp,
    };
    vec![
        GemGroup::untitled(vec![
            page(GemListRowTitle::TermsOfService, PublicUrl::TermsOfService),
            page(GemListRowTitle::PrivacyPolicy, PublicUrl::PrivacyPolicy),
            page(GemListRowTitle::Website, PublicUrl::Website),
            page(GemListRowTitle::GitHub, PublicUrl::CodebaseAndroid),
        ]),
        GemGroup::untitled(
            [
                Some(GemListRow::Text {
                    title: GemListRowTitle::Version,
                    value: format!("{version} ({build})"),
                }),
                update.map(|release| GemListRow::Url {
                    title: GemListRowTitle::UpdateApp,
                    value: Some(release.version),
                    icon: GemListRowIcon::AppLogo,
                    url: PublicUrl::for_store(release.store).url(),
                    target: GemUrlTarget::External,
                }),
            ]
            .into_iter()
            .flatten()
            .collect(),
        ),
    ]
}

pub fn sections(wallets_count: usize, notifications_available: bool, developer_enabled: bool) -> Vec<GemGroup> {
    let link = |title: GemListRowTitle, icon: GemListRowIcon, action: GemRowAction| GemListRow::Link { title, value: None, icon, action };
    [
        vec![
            GemListRow::Link {
                title: GemListRowTitle::Wallets,
                value: Some(wallets_count.to_string()),
                icon: GemListRowIcon::Wallets,
                action: GemRowAction::Wallets,
            },
            link(GemListRowTitle::Security, GemListRowIcon::Security, GemRowAction::Security),
        ],
        [
            notifications_available.then(|| link(GemListRowTitle::Notifications, GemListRowIcon::Notifications, GemRowAction::Notifications)),
            Some(link(GemListRowTitle::Preferences, GemListRowIcon::Preferences, GemRowAction::Preferences)),
        ]
        .into_iter()
        .flatten()
        .collect(),
        vec![link(GemListRowTitle::WalletConnect, GemListRowIcon::WalletConnect, GemRowAction::WalletConnect)],
        [
            Some(link(GemListRowTitle::AboutUs, GemListRowIcon::AboutUs, GemRowAction::AboutUs)),
            developer_enabled.then(|| link(GemListRowTitle::Developer, GemListRowIcon::Developer, GemRowAction::Developer)),
        ]
        .into_iter()
        .flatten()
        .collect(),
    ]
    .into_iter()
    .filter(|rows: &Vec<GemListRow>| !rows.is_empty())
    .map(GemGroup::untitled)
    .collect()
}

#[cfg(test)]
mod tests {
    use super::*;
    use primitives::PlatformStore;

    #[test]
    fn test_notifications_offer_the_push_toggle_and_the_price_alerts_link() {
        let sections = notifications_sections(true);

        assert_eq!(
            sections.iter().map(|section| section.rows()).collect::<Vec<_>>(),
            vec![
                vec![GemListRow::toggle(GemListRowTitle::Notifications, GemListRowIcon::None, true, GemRowAction::PushNotifications)],
                vec![GemListRow::Link {
                    title: GemListRowTitle::PriceAlerts,
                    value: None,
                    icon: GemListRowIcon::PriceAlerts,
                    action: GemRowAction::PriceAlerts,
                }],
            ]
        );
        assert!(matches!(notifications_sections(false)[0].rows()[0], GemListRow::Toggle { is_on: false, .. }));
    }

    fn preferences_input(language: Option<&str>) -> PreferencesInput {
        PreferencesInput {
            currency: Currency::GBP,
            language: language.map(str::to_string),
            appearance: "System".to_string(),
        }
    }

    #[test]
    fn test_the_preference_rows_carry_the_flagged_currency_and_drop_the_language_a_platform_cannot_set() {
        let sections = preferences_sections(preferences_input(Some("English")));

        assert_eq!(
            sections.first().and_then(|section| section.rows().first().cloned()),
            Some(GemListRow::Link {
                title: GemListRowTitle::Currency,
                value: Some("\u{1f1ec}\u{1f1e7} GBP".to_string()),
                icon: GemListRowIcon::Currency,
                action: GemRowAction::Currency,
            })
        );
        assert_eq!(
            sections.first().map(|section| section.rows().iter().filter_map(row_title).collect::<Vec<_>>()),
            Some(vec![GemListRowTitle::Currency, GemListRowTitle::Language, GemListRowTitle::Appearance, GemListRowTitle::Networks, GemListRowTitle::Contacts])
        );
        assert_eq!(
            preferences_sections(preferences_input(None)).first().map(|section| section.rows().iter().filter_map(row_title).collect::<Vec<_>>()),
            Some(vec![GemListRowTitle::Currency, GemListRowTitle::Appearance, GemListRowTitle::Networks, GemListRowTitle::Contacts])
        );
    }

    #[test]
    fn test_the_lock_rows_show_only_once_authentication_is_on() {
        let input = |authentication_enabled: bool| GemSecurityInput {
            authentication_enabled,
            authentication_name: Some("Face ID".to_string()),
            lock_period: GemLockPeriod::Immediate,
            privacy_cover: true,
            block_screenshots: false,
        };

        assert_eq!(
            security_sections(input(false), false).first().map(|section| section.rows().len()),
            Some(1),
            "a device without authentication offers only the switch that turns it on"
        );
        assert!(
            matches!(security_sections(input(true), false).first().and_then(|section| section.rows().first().cloned()), Some(GemListRow::Toggle { label: GemLocalizedText::EnableValue { value }, .. }) if value == "Face ID"),
            "the switch names the method it turns on"
        );
        assert_eq!(
            security_sections(input(true), false).first().map(|section| section.rows().iter().filter_map(row_title).collect::<Vec<_>>()),
            Some(vec![GemListRowTitle::LockPeriod])
        );
        assert_eq!(
            security_sections(input(true), false).first().and_then(|section| section.rows().last().cloned()),
            Some(GemListRow::Picker {
                title: GemListRowTitle::LockPeriod,
                value: GemLocalizedText::LockPeriod { period: GemLockPeriod::Immediate },
                icon: GemListRowIcon::None,
                action: GemRowAction::LockPeriod,
            }),
            "the lock row names the stored period, and each app words it"
        );
        for locked in [true, false] {
            let groups = security_sections(input(locked), false);
            assert_eq!(groups.len(), 2);
            assert_eq!(
                groups[1].rows(),
                vec![
                    GemListRow::toggle(GemListRowTitle::HideBalance, GemListRowIcon::None, false, GemRowAction::HideBalance),
                    GemListRow::toggle(GemListRowTitle::PrivacyCover, GemListRowIcon::None, true, GemRowAction::PrivacyCover),
                    GemListRow::toggle(GemListRowTitle::BlockScreenshots, GemListRowIcon::None, false, GemRowAction::BlockScreenshots),
                ]
            );
        }
    }

    #[test]
    fn test_about_links_to_the_fork_without_a_community_section() {
        let sections = about_sections("1.0".into(), "1".into(), None);
        assert_eq!(sections.len(), 2);
        assert_eq!(
            sections[0].rows().last(),
            Some(&GemListRow::Url {
                title: GemListRowTitle::GitHub,
                value: None,
                icon: GemListRowIcon::None,
                url: "https://github.com/ormaie/wallet".into(),
                target: GemUrlTarget::InApp,
            })
        );
    }

    #[test]
    fn test_the_about_screen_offers_the_update_only_when_a_release_is_newer() {
        let plain = about_sections("1.2.3".to_string(), "345".to_string(), None);
        assert_eq!(
            plain.last().map(|section| section.rows()),
            Some(vec![GemListRow::Text {
                title: GemListRowTitle::Version,
                value: "1.2.3 (345)".to_string()
            }]),
            "the row composes the version and the build here, so both apps read the same text"
        );

        let update = about_sections("1.2.3".to_string(), "345".to_string(), Some(Release::new(PlatformStore::AppStore, "1.3.0".to_string(), false)));
        assert_eq!(
            update.last().and_then(|section| section.rows().last().cloned()),
            Some(GemListRow::Url {
                title: GemListRowTitle::UpdateApp,
                value: Some("1.3.0".to_string()),
                icon: GemListRowIcon::AppLogo,
                url: PublicUrl::AppStore.url(),
                target: GemUrlTarget::External,
            }),
            "the row points at the store the release came from, and a store page opens outside the app"
        );

        let mac = about_sections("1.2.3".to_string(), "345".to_string(), Some(Release::new(PlatformStore::MacDmg, "1.3.0".to_string(), false)));
        assert_eq!(
            mac.last().and_then(|section| section.rows().last().cloned()),
            Some(GemListRow::Url {
                title: GemListRowTitle::UpdateApp,
                value: Some("1.3.0".to_string()),
                icon: GemListRowIcon::AppLogo,
                url: "https://downloads.gemwallet.com/dmg/gem_wallet_latest.dmg".to_string(),
                target: GemUrlTarget::External,
            }),
            "the Mac app has no store, so the row downloads the latest DMG"
        );
    }

    #[test]
    fn test_the_settings_rows_follow_what_the_device_and_wallet_offer() {
        let titles = |sections: Vec<GemGroup>| sections.iter().map(|section| section.rows().iter().filter_map(row_title).collect::<Vec<_>>()).collect::<Vec<_>>();

        assert_eq!(
            titles(sections(3, true, true)),
            vec![
                vec![GemListRowTitle::Wallets, GemListRowTitle::Security],
                vec![GemListRowTitle::Notifications, GemListRowTitle::Preferences],
                vec![GemListRowTitle::WalletConnect],
                vec![GemListRowTitle::AboutUs, GemListRowTitle::Developer],
            ]
        );

        assert_eq!(
            titles(sections(1, false, false)),
            vec![
                vec![GemListRowTitle::Wallets, GemListRowTitle::Security],
                vec![GemListRowTitle::Preferences],
                vec![GemListRowTitle::WalletConnect],
                vec![GemListRowTitle::AboutUs],
            ],
            "a device without notifications drops that row"
        );

        assert_eq!(
            sections(3, false, false).first().and_then(|section| section.rows().first().cloned()),
            Some(GemListRow::Link {
                title: GemListRowTitle::Wallets,
                value: Some("3".to_string()),
                icon: GemListRowIcon::Wallets,
                action: GemRowAction::Wallets,
            }),
            "the wallets row counts the wallets the screen was given"
        );
    }

    #[test]
    fn test_a_row_names_what_tapping_it_does_and_a_plain_row_names_nothing() {
        let settings = sections(1, true, true);
        let security = security_sections(
            GemSecurityInput {
                authentication_enabled: true,
                authentication_name: None,
                lock_period: GemLockPeriod::Immediate,
                privacy_cover: false,
                block_screenshots: true,
            },
            false,
        );

        assert_eq!(settings[0].rows()[0].action(), Some(GemRowAction::Wallets));
        assert_eq!(settings.last().and_then(|section| section.rows().last().and_then(GemListRow::action)), Some(GemRowAction::Developer));
        assert_eq!(security[0].rows().iter().map(GemListRow::action).collect::<Vec<_>>(), vec![Some(GemRowAction::Authentication), Some(GemRowAction::LockPeriod)]);
        assert_eq!(about_sections("1.0".to_string(), "1".to_string(), None).last().and_then(|section| section.rows().first().and_then(GemListRow::action)), None);
    }

    fn row_title(row: &GemListRow) -> Option<GemListRowTitle> {
        match row {
            GemListRow::Latency { title, .. }
            | GemListRow::Notice { title, .. }
            | GemListRow::Link { title, .. }
            | GemListRow::Text { title, .. }
            | GemListRow::Amount { title, .. }
            | GemListRow::Rate { title, .. }
            | GemListRow::Action { title, .. }
            | GemListRow::Quote { title, .. }
            | GemListRow::Ranked { title, .. }
            | GemListRow::AllTime { title, .. }
            | GemListRow::Identifier { title, .. }
            | GemListRow::Duration { title, .. }
            | GemListRow::Label { title, .. }
            | GemListRow::Verification { title, .. }
            | GemListRow::Date { title, .. }
            | GemListRow::Network { title, .. }
            | GemListRow::Url { title, .. }
            | GemListRow::Picker { title, .. }
            | GemListRow::Lines { title, .. }
            | GemListRow::Provider { title, .. }
            | GemListRow::App { title, .. }
            | GemListRow::Wallet { title, .. }
            | GemListRow::Memo { title, .. } => Some(*title),
            GemListRow::Toggle {
                label: GemLocalizedText::RowTitle { title }, ..
            }
            | GemListRow::Field {
                title: GemLocalizedText::RowTitle { title }, ..
            } => Some(*title),
            GemListRow::Toggle { .. }
            | GemListRow::Field { .. }
            | GemListRow::Social { .. }
            | GemListRow::Icon { .. }
            | GemListRow::AssetChange { .. }
            | GemListRow::Avatar { .. }
            | GemListRow::WalletAvatar { .. }
            | GemListRow::Address { .. }
            | GemListRow::Explorer { .. }
            | GemListRow::Loading
            | GemListRow::Error { .. } => None,
        }
    }
}

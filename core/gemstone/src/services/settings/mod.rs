pub mod rules;
#[cfg(test)]
pub(crate) mod testkit;

use std::sync::Arc;

use primitives::{Release, WalletListItem};

use crate::models::list::GemGroup;
use crate::services::localization::GemLocalizedText;
use crate::services::preferences::GemPreferencesService;
use crate::services::wallet_session;

pub use rules::{GemAboutViewState, GemPickerOption, GemSecurityInput};

#[derive(uniffi::Object)]
pub struct GemSettingsService {
    preferences: Arc<GemPreferencesService>,
}

#[uniffi::export]
impl GemSettingsService {
    #[uniffi::constructor]
    pub fn new(preferences: Arc<GemPreferencesService>) -> Self {
        Self { preferences }
    }

    pub fn preferences_sections(&self, language: Option<String>, appearance: String) -> Vec<GemGroup> {
        rules::preferences_sections(rules::PreferencesInput {
            currency: self.preferences.get_currency(),
            language,
            appearance,
        })
    }

    pub fn security_sections(&self, input: GemSecurityInput) -> Vec<GemGroup> {
        rules::security_sections(input, self.preferences.is_hide_balance_enabled())
    }

    pub fn sections(&self, wallets: Vec<WalletListItem>, notifications_available: bool) -> Vec<GemGroup> {
        rules::sections(wallets.len(), notifications_available, wallet_session::rules::shows_rewards(&wallets), self.preferences.is_developer_enabled())
    }
}

#[uniffi::export]
pub fn notifications_sections(push_enabled: bool) -> Vec<GemGroup> {
    rules::notifications_sections(push_enabled)
}

#[uniffi::export]
pub fn about_view_state(version: String, build: String, update: Option<Release>, developer_enabled: bool) -> GemAboutViewState {
    GemAboutViewState {
        sections: rules::about_sections(version, build, update),
        developer_toggle: match developer_enabled {
            true => GemLocalizedText::DisableDeveloper,
            false => GemLocalizedText::EnableDeveloper,
        },
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_the_about_view_state_names_the_developer_toggle_from_the_flag() {
        assert_eq!(about_view_state("1".to_string(), "2".to_string(), None, false).developer_toggle, GemLocalizedText::EnableDeveloper);
        assert_eq!(about_view_state("1".to_string(), "2".to_string(), None, true).developer_toggle, GemLocalizedText::DisableDeveloper);
    }

    #[test]
    fn test_security_settings_show_the_stored_balance_visibility() {
        use crate::models::list::{GemListRow, GemRowAction};
        use crate::services::security::GemLockPeriod;

        let service = GemSettingsService::mock();
        let toggle_on = |sections: Vec<GemGroup>, action: GemRowAction| {
            sections.iter().flat_map(|section| section.rows()).find_map(|row| match row {
                GemListRow::Toggle { is_on, action: row_action, .. } if row_action == action => Some(is_on),
                _ => None,
            })
        };
        let security = || {
            service.security_sections(GemSecurityInput {
                authentication_enabled: false,
                authentication_name: None,
                lock_period: GemLockPeriod::OneMinute,
            })
        };

        assert_eq!(toggle_on(security(), GemRowAction::HideBalance), Some(false));

        service.preferences.set_hide_balance_enabled(true).unwrap();

        assert_eq!(toggle_on(security(), GemRowAction::HideBalance), Some(true));
    }
}

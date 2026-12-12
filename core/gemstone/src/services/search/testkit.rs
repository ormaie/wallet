use std::sync::{Arc, Mutex};

use async_trait::async_trait;
use primitives::{AssetId, AssetList, Wallet};

use super::{GemSearchService, GemSearchStore};
use crate::api::GemApiClient;
use crate::gateway::GemGateway;
use crate::services::assets::GemAssetsService;
use crate::services::assets::testkit::MemoryAssetStore;
use crate::services::balance::GemBalanceService;
use crate::services::balance::testkit::MemoryBalanceStore;
use crate::services::error::GemServiceError;
use crate::services::node::GemNodeService;
use crate::services::preferences::testkit::MemoryPreferencesStore;
use crate::services::price::GemPriceService;
use crate::services::price::testkit::MemoryPriceStore;
use crate::services::stream::testkit::SubscriptionTestkit;
use crate::services::wallet::testkit::MemoryWalletStore;
use crate::services::wallet_session::GemWalletSessionService;
use crate::services::wallet_session::testkit::MemoryWalletSessionStore;
use crate::testkit::{EmptyPreferences, TestAlienProvider};

#[derive(Default)]
pub struct MemorySearchStore {
    pub assets: Mutex<Vec<(String, Vec<AssetId>)>>,
    pub lists: Mutex<Vec<(String, Vec<AssetList>)>>,
}

#[async_trait]
impl GemSearchStore for MemorySearchStore {
    async fn set_assets(&self, key: String, asset_ids: Vec<AssetId>) -> Result<(), GemServiceError> {
        self.assets.lock().unwrap().push((key, asset_ids));
        Ok(())
    }
    async fn set_lists(&self, key: String, lists: Vec<AssetList>) -> Result<(), GemServiceError> {
        self.lists.lock().unwrap().push((key, lists));
        Ok(())
    }
}

pub struct SearchTestkit {
    pub service: GemSearchService,
    pub provider: Arc<TestAlienProvider>,
    pub wallet: Wallet,
    pub asset_store: Arc<MemoryAssetStore>,
    pub prices: Arc<MemoryPriceStore>,
    pub balances: Arc<MemoryBalanceStore>,
    pub store: Arc<MemorySearchStore>,
}

impl SearchTestkit {
    pub fn with_status(status: u16) -> Self {
        Self::with_provider(TestAlienProvider::with_status(status))
    }

    pub fn with_bodies(bodies: &[(&str, &str)]) -> Self {
        Self::with_provider(TestAlienProvider::with_json_by_path(200, bodies))
    }

    fn with_provider(provider: TestAlienProvider) -> Self {
        let wallet = Wallet::mock();
        let preferences_store = Arc::new(MemoryPreferencesStore::default());
        let wallets = Arc::new(MemoryWalletStore::with_wallets(vec![wallet.clone()]));
        let session = Arc::new(GemWalletSessionService::new(
            Arc::new(MemoryWalletSessionStore {
                current: Mutex::new(Some(wallet.id.clone())),
            }),
            wallets.clone(),
        ));
        let provider = Arc::new(provider);
        let gateway = Arc::new(GemGateway::new(provider.clone(), Arc::new(GemNodeService::mock()), preferences_store, Arc::new(EmptyPreferences)));
        let asset_store = Arc::new(MemoryAssetStore::default());
        let assets = Arc::new(GemAssetsService::mock(provider.clone(), asset_store.clone()));
        let balances = Arc::new(MemoryBalanceStore::default());
        let balance = Arc::new(GemBalanceService::new(gateway.clone(), balances.clone(), assets.clone(), session.clone(), Arc::new(SubscriptionTestkit::new(&[], &[]).service)));
        let prices = Arc::new(MemoryPriceStore::default());
        let store = Arc::new(MemorySearchStore::default());
        let service = GemSearchService::new(
            Arc::new(GemApiClient::new(provider.clone())),
            Arc::new(GemAssetsService::mock_with_price_store(provider.clone(), asset_store.clone(), prices.clone())),
            balance,
            Arc::new(GemPriceService::mock(prices.clone())),
            store.clone(),
        );
        Self {
            service,
            provider,
            wallet: Wallet::mock(),
            asset_store,
            prices,
            balances,
            store,
        }
    }
}

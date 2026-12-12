use std::sync::Arc;

use primitives::{PlatformStore, Wallet};

use super::GemAppStartService;
use crate::api::{GemApiClient, GemDeviceApiClient};
use crate::services::asset_discovery::testkit::DiscoveryTestkit;
use crate::services::assets::testkit::MemoryAssetStore;
use crate::services::banner::GemBannerService;
use crate::services::banner::testkit::MemoryBannerStore;
use crate::services::config::GemConfigService;
use crate::services::device::GemDeviceService;
use crate::services::node::GemNodeService;
use crate::services::node::testkit::MemoryNodeStore;
use crate::services::preferences::GemPreferencesService;
use crate::services::preferences::testkit::MemoryPreferencesStore;
use crate::services::wallet::testkit::{OTHER_PHRASE, PHRASE, WalletTestkit};
use crate::services::wallet_configuration::GemWalletConfigurationService;
use crate::testkit::TestAlienProvider;

pub struct AppStartTestkit {
    pub service: GemAppStartService,
    pub wallets: WalletTestkit,
    pub banners: Arc<MemoryBannerStore>,
    pub assets: Arc<MemoryAssetStore>,
    pub nodes: Arc<GemNodeService>,
    pub node_store: Arc<MemoryNodeStore>,
    pub first: Wallet,
    pub second: Wallet,
}

impl AppStartTestkit {
    pub async fn new() -> Self {
        let provider = Arc::new(TestAlienProvider::with_json_by_path(200, &[]));
        let wallets = WalletTestkit::new();
        let first = wallets.import("First", PHRASE).await;
        let second = wallets.import("Second", OTHER_PHRASE).await;
        let discovery = DiscoveryTestkit::with_provider(provider.clone(), first.clone());
        *discovery.wallets.wallets.lock().unwrap() = vec![first.clone(), second.clone()];
        let preferences = Arc::new(GemPreferencesService::new(Arc::new(MemoryPreferencesStore::default())));
        let device_api = Arc::new(GemDeviceApiClient::mock(provider.clone()));
        let banner_store = Arc::new(MemoryBannerStore::default());
        let banners = Arc::new(GemBannerService::new(banner_store.clone(), primitives::Platform::IOS));
        let node_store = Arc::new(MemoryNodeStore::default());
        let nodes = Arc::new(GemNodeService::new(node_store.clone(), Arc::new(MemoryPreferencesStore::default())));
        let service = GemAppStartService::new(
            Arc::new(GemConfigService::new(Arc::new(GemApiClient::new(provider)), preferences.clone(), PlatformStore::Local)),
            banners.clone(),
            discovery.assets.clone(),
            discovery.balance.clone(),
            Arc::new(GemWalletConfigurationService::new(device_api.clone(), banners, discovery.wallet_preferences.clone())),
            wallets.service.clone(),
            GemDeviceService::mock(device_api, discovery.session.clone(), preferences),
            nodes.clone(),
        );
        Self {
            service,
            wallets,
            banners: banner_store,
            assets: discovery.asset_store,
            nodes,
            node_store,
            first,
            second,
        }
    }
}

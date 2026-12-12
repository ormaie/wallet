use links::Deeplink;
use primitives::{AssetId, Chain};

#[uniffi::remote(Enum)]
pub enum Deeplink {
    Asset { asset_id: AssetId },
    Perpetuals,
    Receive { asset_id: AssetId },
    Buy { asset_id: AssetId, amount: Option<i32> },
    Sell { asset_id: AssetId, amount: Option<i32> },
    Swap { asset_id: AssetId },
    Address { chain: Chain, address: String },
}

#[derive(Default, uniffi::Object)]
pub struct GemDeeplinkService {}

#[uniffi::export]
impl GemDeeplinkService {
    #[uniffi::constructor]
    pub fn new() -> Self {
        Self {}
    }
}

impl GemDeeplinkService {
    pub fn build_url(&self, deeplink: Deeplink) -> String {
        deeplink.to_url()
    }
}

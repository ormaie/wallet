use primitives::{Asset, AssetBasic, Chain, ChainAsset};

use super::rules::default_asset_basic;
use crate::models::asset::chain_asset_wrapper;

#[derive(Default, uniffi::Object)]
pub struct GemAssetConfigService {}

#[uniffi::export]
impl GemAssetConfigService {
    #[uniffi::constructor]
    pub fn new() -> Self {
        Self {}
    }

    pub fn default_asset_basic(&self, asset: Asset) -> AssetBasic {
        default_asset_basic(asset)
    }

    pub fn chain_asset(&self, chain: Chain) -> ChainAsset {
        chain_asset_wrapper(chain)
    }
}

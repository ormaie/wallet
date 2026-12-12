use primitives::Wallet;

pub fn can_choose_wallet(wallets: &[Wallet]) -> bool {
    wallets.len() > 1
}

#[cfg(test)]
mod tests {
    use super::*;
    use primitives::WalletType;

    #[test]
    fn test_a_wallet_can_be_chosen_only_when_there_is_more_than_one() {
        let wallet = Wallet::mock_with_type(WalletType::Multicoin, &[]);

        assert!(!can_choose_wallet(&[]));
        assert!(!can_choose_wallet(std::slice::from_ref(&wallet)));
        assert!(can_choose_wallet(&[wallet.clone(), wallet]));
    }
}

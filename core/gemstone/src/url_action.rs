use links::WalletConnectLink;

#[uniffi::remote(Enum)]
pub enum WalletConnectLink {
    Connect { uri: String },
    Request,
    Session { topic: String },
}

#[cfg(test)]
mod tests {
    use super::*;
    use links::{Deeplink, UrlAction};
    use primitives::{AssetId, Chain, Payment, PaymentLink};

    #[test]
    fn test_url_action() {
        let url_action = ::payment::classify_url;
        assert_eq!(
            url_action("https://gemwallet.com/tokens/bitcoin"),
            Some(UrlAction::Deeplink {
                deeplink: Deeplink::Asset {
                    asset_id: AssetId::from_chain(Chain::Bitcoin),
                },
            })
        );
        assert_eq!(
            url_action("gem://wc?sessionTopic=abc"),
            Some(UrlAction::WalletConnect {
                link: WalletConnectLink::Session { topic: "abc".to_string() },
            })
        );
        assert_eq!(
            url_action("solana:https%3A%2F%2Fapi.spherepay.co%2Fv1%2Fpublic%2FpaymentLink%2Fpay%2FpaymentLink_1"),
            Some(UrlAction::Payment {
                payment: Payment::Link {
                    link: PaymentLink::SolanaPay {
                        url: "https://api.spherepay.co/v1/public/paymentLink/pay/paymentLink_1".to_string(),
                    }
                },
            })
        );
        assert_eq!(
            url_action("https://pay.walletconnect.com/?pid=pay_123"),
            Some(UrlAction::Payment {
                payment: Payment::Link {
                    link: PaymentLink::WalletConnectPay { payment_id: "pay_123".to_string() },
                },
            })
        );
        assert_eq!(url_action("https://example.com"), None);
    }
}

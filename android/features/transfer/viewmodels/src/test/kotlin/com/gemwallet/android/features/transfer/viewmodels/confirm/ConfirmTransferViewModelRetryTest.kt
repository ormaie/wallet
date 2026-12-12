package com.gemwallet.android.features.transfer.viewmodels.confirm

import com.gemwallet.android.ext.toGem
import com.gemwallet.android.ext.toIdentifier
import com.gemwallet.android.testkit.mockAccount
import com.gemwallet.android.testkit.mockAsset
import com.gemwallet.android.testkit.mockAssetId
import com.gemwallet.android.testkit.mockGemAssetBalance
import com.gemwallet.android.testkit.mockGemConfirmFee
import com.gemwallet.android.testkit.mockGemConfirmHeader
import com.gemwallet.android.testkit.mockGemConfirmLoad
import com.gemwallet.android.testkit.mockGemConfirmLoadOptions
import com.gemwallet.android.testkit.mockGemConfirmMetadata
import com.gemwallet.android.testkit.mockGemConfirmScreen
import com.gemwallet.android.testkit.mockGemConfirmSimulationState
import com.gemwallet.android.testkit.mockGemTransferData
import com.gemwallet.android.testkit.mockHyperCoreBtc
import com.wallet.core.primitives.Chain
import com.wallet.core.primitives.Currency
import com.wallet.core.primitives.FeePriority
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import uniffi.gemstone.GemConfirmAction
import uniffi.gemstone.GemConfirmException
import uniffi.gemstone.GemConfirmFeeSelection
import uniffi.gemstone.GemConfirmPhase
import uniffi.gemstone.GemConfirmation
import uniffi.gemstone.GemQrSignSession
import uniffi.gemstone.GemQrSignStep
import uniffi.gemstone.GemRecipient
import uniffi.gemstone.GemTransferAmountResult
import uniffi.gemstone.GemTransferData
import uniffi.gemstone.TransactionInputType
import uniffi.gemstone.TransferAmount
import uniffi.gemstone.feeAmount
import java.math.BigInteger

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmTransferViewModelRetryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val asset = mockHyperCoreBtc()
    private val account = mockAccount(chain = Chain.HyperCore)
    private val confirmation = mockk<GemConfirmation> {
        every { rowContents(any()) } returns emptyList()
        every { networkFeeScreen(any()) } returns null
    }.stubViewState()

    @get:Rule
    val confirm = ConfirmTransferRule(testDispatcher, account)

    @Test
    fun retryAndRefreshUseTheCurrentFeeSelection() = runTest(testDispatcher) {
        val viewModel = viewModel(mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem())))
        advanceUntilIdle()

        coVerify(exactly = 1) { confirmation.load(any()) }
        assertEquals(GemConfirmPhase.FAILED, viewModel.screen.value.phase)

        viewModel.confirm { _, _ -> fail("a failed load retries without authentication") }
        advanceUntilIdle()

        coVerify(exactly = 2) { confirmation.load(any()) }
        assertEquals(GemConfirmPhase.READY, viewModel.screen.value.phase)

        viewModel.changeFeePriority(FeePriority.Fast)
        advanceUntilIdle()
        viewModel.load()
        advanceUntilIdle()
        coVerify(exactly = 4) { confirmation.load(any()) }
        coVerify(exactly = 2) { confirmation.load(match { it.feeSelection == GemConfirmFeeSelection.Priority(FeePriority.Fast.toGem()) }) }
    }

    @Test
    fun aFailedSendShowsItsErrorAndConfirmSendsAgainWithoutReloading() = runTest(testDispatcher) {
        val viewModel = viewModel(mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem()), recipient = GemRecipient(address = "recipient"), value = BigInteger.ONE))
        coEvery { confirmation.submit() } throws GemConfirmException.Broadcast("rejected")
        viewModel.load()
        advanceUntilIdle()

        viewModel.confirm { _, onSuccess -> onSuccess() }
        advanceUntilIdle()

        assertNotNull(viewModel.executeErrorText.value)
        assertEquals(GemConfirmPhase.READY, viewModel.screen.value.phase)
        assertEquals(GemConfirmAction.EXECUTE, viewModel.screen.value.action())
        coVerify(exactly = 2) { confirmation.load(any()) }

        viewModel.dismissExecuteError()
        viewModel.confirm { _, onSuccess -> onSuccess() }
        advanceUntilIdle()

        assertNotNull(viewModel.executeErrorText.value)
        coVerify(exactly = 2) { confirmation.submit() }
        coVerify(exactly = 2) { confirmation.load(any()) }
    }

    @Test
    fun aConfirmWaitingOnAuthStopsRefreshingAndCancelReturnsToALiveConfirm() = runTest(testDispatcher) {
        val viewModel = viewModel(mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem()), recipient = GemRecipient(address = "recipient"), value = BigInteger.ONE))
        viewModel.load()
        advanceUntilIdle()

        var cancelAuth: (() -> Unit)? = null
        viewModel.confirm { onCancel, _ ->
            assertEquals(GemConfirmPhase.CONFIRMING, viewModel.screen.value.phase)
            assertFalse(viewModel.screen.value.refreshes())
            assertNull(viewModel.screen.value.action())
            cancelAuth = onCancel
        }

        checkNotNull(cancelAuth).invoke()
        assertEquals(GemConfirmPhase.READY, viewModel.screen.value.phase)
        assertTrue(viewModel.screen.value.refreshes())
        assertEquals(GemConfirmAction.EXECUTE, viewModel.screen.value.action())
        coVerify(exactly = 0) { confirmation.submit() }
    }

    @Test
    fun aQrColdWalletConfirmsWithoutAuthAndDismissReturnsToALiveConfirm() = runTest(testDispatcher) {
        val qrSession = mockk<GemQrSignSession> {
            every { currentStep() } returns GemQrSignStep(
                stepIndex = 0u,
                totalSteps = 1u,
                urType = "eth-sign-request",
                urFrames = listOf("ur:eth-sign-request/test"),
            )
        }
        every { confirmation.requiresQrSign() } returns true
        every { confirmation.prepareQrSign() } returns qrSession
        val viewModel = viewModel(mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem()), recipient = GemRecipient(address = "recipient"), value = BigInteger.ONE))
        viewModel.load()
        advanceUntilIdle()

        viewModel.confirm { _, _ -> fail("a QR cold wallet confirms without device authentication") }
        advanceUntilIdle()

        assertEquals(GemConfirmPhase.CONFIRMING, viewModel.screen.value.phase)
        assertFalse(viewModel.screen.value.refreshes())
        assertEquals(listOf("ur:eth-sign-request/test"), viewModel.qrSignState.value?.urFrames)
        coVerify(exactly = 0) { confirmation.submit() }

        viewModel.dismissQrSign()
        assertNull(viewModel.qrSignState.value)
        assertEquals(GemConfirmPhase.READY, viewModel.screen.value.phase)
        assertTrue(viewModel.screen.value.refreshes())
    }

    private fun viewModel(transfer: GemTransferData): ConfirmTransferViewModel {
        every { confirmation.errorInfo(any()) } returns null
        every { confirm.confirmService.confirmation(any(), transfer, any()) } returns confirmation
        every { confirmation.screen() } returns mockGemConfirmScreen()
        every { confirmation.loadOptions() } returns mockGemConfirmLoadOptions()
        every { confirmation.header(any()) } returns mockGemConfirmHeader()
        coEvery { confirmation.state() } returns
            mockGemConfirmLoad(
                transfer = mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem()), recipient = GemRecipient(address = "recipient"), value = BigInteger.ONE),
                sender = mockAccount(chain = asset.id.chain).toGem(),
                feeAsset = asset.toGem(),
                metadata = mockGemConfirmMetadata(assetBalance = mockGemAssetBalance(assetId = asset.id.toIdentifier(), isActive = true), feeAssetBalance = mockGemAssetBalance(assetId = asset.id.toIdentifier(), isActive = true)),
                simulation = mockGemConfirmSimulationState(chain = asset.id.chain.string),
            )
        var calls = 0
        coEvery { confirmation.load(any()) } answers {
            calls += 1
            if (calls == 1) {
                throw IllegalStateException("preload failed")
            } else {
                mockGemConfirmLoad(
                    transfer = mockGemTransferData(inputType = TransactionInputType.Transfer(asset.toGem()), recipient = GemRecipient(address = "recipient"), value = BigInteger.ONE),
                    sender = mockAccount(chain = asset.id.chain).toGem(),
                    feeAsset = asset.toGem(),
                    metadata = mockGemConfirmMetadata(assetBalance = mockGemAssetBalance(assetId = asset.id.toIdentifier(), isActive = true), feeAssetBalance = mockGemAssetBalance(assetId = asset.id.toIdentifier(), isActive = true)),
                    simulation = mockGemConfirmSimulationState(chain = asset.id.chain.string),
                    fee = mockGemConfirmFee(
                        value = BigInteger.ONE,
                        formatted = feeAmount(mockAsset(id = mockAssetId(chain = Chain.Ethereum), name = "Ethereum", symbol = "ETH", decimals = 18u).toGem(), BigInteger.ONE, null, Currency.USD.toGem()),
                        selectedPriority = FeePriority.Normal.toGem(),
                        amount = GemTransferAmountResult.Amount(TransferAmount(value = BigInteger.ONE, networkFee = BigInteger.ONE, isMaxAmount = false)),
                    ),
                )
            }
        }
        return confirm.viewModel(transfer)
    }
}

package com.gemwallet.android.features.onboarding.presents

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.buttons.MainActionButton
import com.gemwallet.android.ui.components.buttons.mainActionButtonColors
import com.gemwallet.android.ui.theme.SceneSizing
import com.gemwallet.android.ui.theme.WalletTheme
import com.gemwallet.android.ui.theme.extraLargeIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.sceneContentPadding

private const val BrandmarkCornerPercent = 29

@Composable
fun OnboardingScene(onCreateWallet: () -> Unit, onImportWallet: () -> Unit) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .fillMaxSize()
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(id = R.drawable.brandmark),
                contentDescription = null,
                modifier = Modifier
                    .size(extraLargeIconSize)
                    .clip(RoundedCornerShape(BrandmarkCornerPercent)),
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(paddingMiddle),
            modifier = Modifier
                .widthIn(max = SceneSizing.buttonMaxWidth)
                .verticalScroll(rememberScrollState())
                .padding(start = sceneContentPadding(), end = sceneContentPadding(), bottom = paddingDefault),
        ) {
            MainActionButton(
                title = stringResource(id = R.string.wallet_create_new_wallet),
                modifier = Modifier.testTag("create"),
                onClick = onCreateWallet,
            )
            MainActionButton(
                title = stringResource(id = R.string.wallet_import_existing_wallet),
                modifier = Modifier.testTag("import"),
                colors = mainActionButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                onClick = onImportWallet,
            )
        }
    }
}

@Preview
@Composable
fun PreviewOnboardingScene() {
    WalletTheme {
        OnboardingScene(onCreateWallet = { }) {
        }
    }
}

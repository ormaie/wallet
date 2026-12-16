package com.gemwallet.android.features.onboarding.presents.create_wallet

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.gemwallet.android.AppUrl
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.DocsInfoButton
import com.gemwallet.android.ui.components.buttons.MainActionButton
import com.gemwallet.android.ui.components.list_item.listItem
import com.gemwallet.android.ui.components.list_item.sectionHeaderHorizontalPadding
import com.gemwallet.android.ui.components.screen.Scene
import com.gemwallet.android.ui.localization.introRes
import com.gemwallet.android.ui.localization.subtitleRes
import com.gemwallet.android.ui.localization.titleRes
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.models.actions.CancelAction
import com.gemwallet.android.ui.style.accentColor
import com.gemwallet.android.ui.theme.SceneSizing
import com.gemwallet.android.ui.theme.WalletTheme
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.space6
import uniffi.gemstone.DocsUrl
import uniffi.gemstone.GemSecurityReminderItem
import uniffi.gemstone.GemSecurityReminderKind
import uniffi.gemstone.securityReminderItems

private const val TabularNumbersFeature = "tnum"
private const val OrdinalDigits = 2

@Composable
fun SecurityReminderScene(title: String = stringResource(R.string.wallet_new_title), kind: GemSecurityReminderKind = GemSecurityReminderKind.PHRASE, onAccept: () -> Unit, onCancel: CancelAction) {
    val items = remember(kind) { securityReminderItems(kind) }

    Scene(
        title = title,
        mainAction = {
            MainActionButton(
                stringResource(R.string.common_continue),
                onClick = onAccept,
            )
        },
        actions = { DocsInfoButton(AppUrl.docs(kind.docsUrl())) },
        onClose = { onCancel() },
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = SceneSizing.contentMaxWidth)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = sectionHeaderHorizontalPadding, vertical = paddingDefault),
                text = stringResource(kind.introRes()),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            items.forEachIndexed { index, item ->
                SecurityReminderItem(
                    ordinal = (index + 1).toString().padStart(OrdinalDigits, '0'),
                    item = item,
                    position = ListPosition.getPosition(index, items.size),
                )
            }
        }
    }
}

@Composable
private fun SecurityReminderItem(ordinal: String, item: GemSecurityReminderItem, position: ListPosition) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .listItem(position)
            .padding(paddingDefault),
        horizontalArrangement = Arrangement.spacedBy(paddingDefault),
    ) {
        Text(
            text = ordinal,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                lineHeight = MaterialTheme.typography.titleMedium.lineHeight,
                fontFeatureSettings = TabularNumbersFeature,
            ),
            color = item.accentColor(),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(space6),
        ) {
            Text(
                text = stringResource(item.titleRes()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(item.subtitleRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

private fun GemSecurityReminderKind.docsUrl(): DocsUrl = when (this) {
    GemSecurityReminderKind.PHRASE -> DocsUrl.WhatIsSecretPhrase
    GemSecurityReminderKind.PRIVATE_KEY, GemSecurityReminderKind.ACCOUNT_KEY -> DocsUrl.WhatIsPrivateKey
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewSecurityReminderScene() {
    WalletTheme {
        SecurityReminderScene(onAccept = {}, onCancel = {})
    }
}

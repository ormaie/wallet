package com.gemwallet.android.features.wallet.presents.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.gemwallet.android.domains.balance.hiddenWhen
import com.gemwallet.android.features.wallet.presents.WalletAction
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.NumericText
import com.gemwallet.android.ui.components.list_head.AssetHeadActions
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.localization.string
import com.gemwallet.android.ui.theme.compactIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingLarge
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.space24
import com.gemwallet.android.ui.theme.tinyIconSize
import uniffi.gemstone.GemHeaderActions
import uniffi.gemstone.GemValueHeader
import uniffi.gemstone.GemValueTone

@Composable
internal fun WalletHeader(header: GemValueHeader?, isBalanceHidden: Boolean, inlineActions: Boolean, onAction: (WalletAction) -> Unit) {
    header ?: return
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val subtitle = header.subtitle?.text?.string(context)
    Column(Modifier.fillMaxWidth().padding(horizontal = space24, vertical = paddingSmall)) {
        Row(
            modifier = Modifier.clip(CircleShape)
                .clickable(role = Role.Button) { onAction(WalletAction.HideBalances) }
                .heightIn(min = paddingLarge)
                .testTag("balance"),
            horizontalArrangement = Arrangement.spacedBy(paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.wallet_total_value), color = colors.secondary, style = MaterialTheme.typography.bodyLarge)
            Icon(
                imageVector = AppIcons.Visibility,
                contentDescription = if (isBalanceHidden) {
                    stringResource(R.string.common_show, stringResource(R.string.wallet_total_value))
                } else {
                    stringResource(R.string.settings_hide_balance)
                },
                modifier = Modifier.size(compactIconSize).drawWithContent {
                    drawContent()
                    if (isBalanceHidden) {
                        drawLine(colors.secondary, Offset.Zero, Offset(size.width, size.height), space2.toPx(), StrokeCap.Round)
                    }
                },
                tint = colors.secondary,
            )
        }
        Column(Modifier.fillMaxWidth().clickable(enabled = !isBalanceHidden, role = Role.Button) { onAction(WalletAction.Portfolio) }) {
            NumericText(
                text = header.title.string(context).hiddenWhen(isBalanceHidden),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-1.5).sp),
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = 50.sp, stepSize = 1.sp),
            )
            if (!subtitle.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(paddingSmall),
                    modifier = Modifier.heightIn(min = paddingLarge),
                ) {
                    if (!isBalanceHidden) {
                        val trend = when (header.subtitle?.tone) {
                            GemValueTone.POSITIVE -> AppIcons.ArrowUpward
                            GemValueTone.NEGATIVE -> AppIcons.ArrowDownward
                            else -> null
                        }
                        if (trend != null) Icon(trend, null, Modifier.size(tinyIconSize))
                    }
                    NumericText(
                        text = subtitle.hiddenWhen(isBalanceHidden),
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(stringResource(R.string.wallet_change_period), color = colors.secondary, style = MaterialTheme.typography.bodyMedium)
                    Icon(AppIcons.KeyboardArrowRight, null, Modifier.size(tinyIconSize), tint = colors.secondary)
                }
            }
        }
    }
    when (val actions = header.actions) {
        GemHeaderActions.WatchOnly -> Column(Modifier.padding(horizontal = paddingDefault)) {
            AssetHeadActions(actions) {}
        }
        is GemHeaderActions.Buttons -> if (inlineActions) WalletButtons(actions, onAction)
        null -> Unit
    }
}

package com.gemwallet.android.ui.components.list_head

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.gemwallet.android.ui.components.image.ListItemImageView
import com.gemwallet.android.ui.components.list_item.ListItemImage
import com.gemwallet.android.ui.theme.headerIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingHalfSmall

enum class CenteredListHeadSubtitleLayout {
    Horizontal,
    Vertical,
}

@Composable
fun CenteredListHead(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    subtitleLayout: CenteredListHeadSubtitleLayout = CenteredListHeadSubtitleLayout.Horizontal,
    bottomPadding: Dp = paddingDefault,
) {
    val subtitleText = subtitle?.takeIf { it.isNotBlank() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = paddingDefault, end = paddingDefault, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        leading?.let {
            it()
            Spacer(modifier = Modifier.height(paddingDefault))
        }
        when {
            subtitleText == null -> CenteredListHeadTitle(title)

            subtitleLayout == CenteredListHeadSubtitleLayout.Horizontal -> Row(
                horizontalArrangement = Arrangement.spacedBy(paddingHalfSmall),
            ) {
                CenteredListHeadTitle(title, modifier = Modifier.weight(1f, fill = false).alignByBaseline())
                CenteredListHeadSubtitle(subtitleText, modifier = Modifier.alignByBaseline())
            }

            else -> {
                CenteredListHeadTitle(title)
                Spacer(modifier = Modifier.height(paddingHalfSmall))
                CenteredListHeadSubtitle(subtitleText, maxLines = Int.MAX_VALUE)
            }
        }
    }
}

@Composable
fun CenteredListHead(
    iconUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconSize: Dp = headerIconSize,
    placeholderText: String? = title.firstOrNull()?.uppercaseChar()?.toString(),
    subtitleLayout: CenteredListHeadSubtitleLayout = CenteredListHeadSubtitleLayout.Horizontal,
    bottomPadding: Dp = paddingDefault,
) {
    CenteredListHead(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        subtitleLayout = subtitleLayout,
        bottomPadding = bottomPadding,
        leading = {
            if (iconUrl != null) {
                ListItemImageView(ListItemImage.Url(iconUrl, placeholderText), size = iconSize)
            }
        },
    )
}

@Composable
private fun CenteredListHeadTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun CenteredListHeadSubtitle(subtitle: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = subtitle,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}

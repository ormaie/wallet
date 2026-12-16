package com.gemwallet.android.features.onboarding.presents.import_wallet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.gemwallet.android.features.onboarding.viewmodels.import_wallet.ImportTabUIModel
import com.gemwallet.android.model.ImportType
import com.gemwallet.android.ui.theme.listItemIconSize
import com.gemwallet.android.ui.theme.paddingHalfSmall
import com.gemwallet.android.ui.theme.paddingMiddle
import com.gemwallet.android.ui.theme.space2

@Composable
internal fun ImportKindTab(tab: ImportTabUIModel, onSelect: (ImportType) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Tab(
        modifier = Modifier
            .padding(space2)
            .heightIn(min = listItemIconSize)
            .clip(RoundedCornerShape(paddingMiddle))
            .background(if (tab.isSelected) colors.background else Color.Transparent),
        selected = tab.isSelected,
        onClick = { onSelect(tab.type) },
        selectedContentColor = colors.onSurface,
        unselectedContentColor = colors.secondary,
    ) {
        Text(
            modifier = Modifier.padding(paddingHalfSmall),
            text = stringResource(tab.title),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
    }
}

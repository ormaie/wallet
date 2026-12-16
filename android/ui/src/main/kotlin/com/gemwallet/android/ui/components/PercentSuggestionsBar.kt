package com.gemwallet.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.gemwallet.android.model.text
import com.gemwallet.android.ui.theme.actionIconSize
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingHalfSmall
import com.gemwallet.android.ui.theme.paddingSmall
import uniffi.gemstone.GemFormattedNumber

@Composable
fun PercentSuggestionsBar(suggestions: List<GemFormattedNumber>, modifier: Modifier = Modifier, onPercentSelected: (Int) -> Unit) {
    SuggestionsBar(
        labels = suggestions.map { it.text() },
        modifier = modifier,
        onSelected = { index -> onPercentSelected(suggestions[index].value.toInt()) },
    )
}

@Composable
fun SuggestionsBar(labels: List<String>, modifier: Modifier = Modifier, onSelected: (Int) -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(paddingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            SuggestionButton(label = label, modifier = Modifier.weight(1f), onClick = { onSelected(index) })
        }
    }
}

@Composable
fun SuggestionButton(label: String, modifier: Modifier = Modifier, isSelected: Boolean? = null, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (isSelected == true) colors.onSurface else colors.background,
        label = "suggestion_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected == true) colors.surface else colors.onSurface,
        label = "suggestion_content",
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(paddingDefault))
            .background(containerColor)
            .then(
                if (isSelected != null) {
                    Modifier.selectable(selected = isSelected, role = Role.Button, onClick = onClick)
                } else {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                },
            )
            .heightIn(min = actionIconSize)
            .padding(paddingHalfSmall),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

package com.gemwallet.android.ui.components.list_item

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import com.gemwallet.android.ui.components.LocalRootTab
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.adaptivePadding
import com.gemwallet.android.ui.theme.alpha50
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.padding16
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space0
import com.gemwallet.android.ui.theme.space1
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.space8

private val normalTopPadding = space8
private val normalBottomPadding = space8

private val largeCornerRadius = padding16
private val smallCornerRadius = space2
private val itemPadding = space1

private val firstItemShape = RoundedCornerShape(topStart = largeCornerRadius, topEnd = largeCornerRadius, bottomStart = smallCornerRadius, bottomEnd = smallCornerRadius)
private val lastItemShape = RoundedCornerShape(bottomStart = largeCornerRadius, bottomEnd = largeCornerRadius, topStart = smallCornerRadius, topEnd = smallCornerRadius)

private val middleItemShape = RoundedCornerShape(smallCornerRadius)
private val singleItemShape = RoundedCornerShape(largeCornerRadius)
private val firstSegmentShape = RoundedCornerShape(topStart = largeCornerRadius, topEnd = largeCornerRadius)
private val lastSegmentShape = RoundedCornerShape(bottomStart = largeCornerRadius, bottomEnd = largeCornerRadius)

private fun ListPosition.topPadding(paddingVertical: Dp?) = when (this) {
    ListPosition.Subhead, ListPosition.First, ListPosition.Single -> paddingVertical ?: normalTopPadding
    ListPosition.Middle, ListPosition.Last -> paddingVertical ?: itemPadding
}

private fun ListPosition.bottomPadding(paddingVertical: Dp?) = when (this) {
    ListPosition.Single -> paddingVertical ?: normalBottomPadding
    ListPosition.Last -> normalBottomPadding
    else -> space0
}

private fun ListPosition.shape() = when (this) {
    ListPosition.Subhead -> null
    ListPosition.First -> firstItemShape
    ListPosition.Middle -> middleItemShape
    ListPosition.Single -> singleItemShape
    ListPosition.Last -> lastItemShape
}

private fun ListPosition.segmentShape() = when (this) {
    ListPosition.Subhead, ListPosition.Middle -> RectangleShape
    ListPosition.First -> firstSegmentShape
    ListPosition.Single -> singleItemShape
    ListPosition.Last -> lastSegmentShape
}

@Composable
fun Modifier.listItemSegment(position: ListPosition, background: Color = MaterialTheme.colorScheme.background): Modifier = padding(horizontal = adaptivePadding(default = largeCornerRadius, compact = paddingSmall))
    .padding(
        top = if (position == ListPosition.First || position == ListPosition.Single) normalTopPadding else space0,
        bottom = if (position == ListPosition.Last || position == ListPosition.Single) normalBottomPadding else space0,
    )
    .clip(position.segmentShape())
    .background(background)

@Composable
fun Modifier.listItem(position: ListPosition = ListPosition.Single, background: Color = MaterialTheme.colorScheme.background, paddingVertical: Dp? = null, paddingHorizontal: Dp? = null): Modifier {
    if (LocalRootTab.current && position != ListPosition.Subhead) {
        val first = position == ListPosition.First || position == ListPosition.Single
        val last = position == ListPosition.Last || position == ListPosition.Single
        val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha50)
        return padding(horizontal = paddingHorizontal ?: adaptivePadding(default = largeCornerRadius, compact = paddingSmall))
            .padding(
                top = if (first) paddingVertical ?: normalTopPadding else space0,
                bottom = if (last) paddingVertical ?: normalBottomPadding else space0,
            )
            .clip(position.segmentShape())
            .background(background)
            .then(
                if (first) {
                    Modifier
                } else {
                    Modifier.drawWithContent {
                        drawContent()
                        val stroke = hairlineThickness.toPx()
                        drawLine(
                            color = dividerColor,
                            start = Offset(0f, stroke / 2f),
                            end = Offset(size.width, stroke / 2f),
                            strokeWidth = stroke,
                        )
                    }
                },
            )
    }
    val positionedModifier = this
        .padding(top = position.topPadding(paddingVertical), bottom = position.bottomPadding(paddingVertical))
        .let { modifier -> position.shape()?.let(modifier::clip) ?: modifier }

    return padding(horizontal = paddingHorizontal ?: adaptivePadding(default = largeCornerRadius, compact = paddingSmall))
        .then(positionedModifier)
        .then(if (position == ListPosition.Subhead) Modifier else Modifier.background(background))
}

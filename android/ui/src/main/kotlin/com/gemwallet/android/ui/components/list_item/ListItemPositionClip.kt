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
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.alpha50
import com.gemwallet.android.ui.theme.hairlineThickness
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space0

private val firstItemShape = RoundedCornerShape(topStart = paddingDefault, topEnd = paddingDefault)
private val lastItemShape = RoundedCornerShape(bottomStart = paddingDefault, bottomEnd = paddingDefault)
private val singleItemShape = RoundedCornerShape(paddingDefault)

@Composable
fun Modifier.listItemSegment(position: ListPosition, background: Color = MaterialTheme.colorScheme.background, paddingVertical: Dp? = null, paddingHorizontal: Dp? = null): Modifier {
    val horizontal = paddingHorizontal ?: ListItemDefaults.horizontalPadding
    val vertical = paddingVertical ?: paddingSmall
    val shape = when (position) {
        ListPosition.Subhead -> return padding(start = horizontal, end = horizontal, top = vertical)
        ListPosition.First -> firstItemShape
        ListPosition.Middle -> RectangleShape
        ListPosition.Last -> lastItemShape
        ListPosition.Single -> singleItemShape
    }
    return padding(
        start = horizontal,
        end = horizontal,
        top = if (position == ListPosition.First || position == ListPosition.Single) vertical else space0,
        bottom = if (position == ListPosition.Last || position == ListPosition.Single) vertical else space0,
    ).clip(shape).background(background)
}

@Composable
fun Modifier.listItem(position: ListPosition = ListPosition.Single, background: Color = MaterialTheme.colorScheme.background, paddingVertical: Dp? = null, paddingHorizontal: Dp? = null): Modifier {
    val segment = listItemSegment(position, background, paddingVertical, paddingHorizontal)
    if (position != ListPosition.Middle && position != ListPosition.Last) return segment

    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha50)
    return segment.drawWithContent {
        drawContent()
        val stroke = hairlineThickness.toPx()
        drawLine(dividerColor, Offset(0f, stroke / 2), Offset(size.width, stroke / 2), strokeWidth = stroke)
    }
}

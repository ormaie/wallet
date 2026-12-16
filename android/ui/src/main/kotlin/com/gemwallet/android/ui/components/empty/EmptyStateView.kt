package com.gemwallet.android.ui.components.empty

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.gemwallet.android.ui.theme.largeIconSize
import com.gemwallet.android.ui.theme.listItemIconSize
import com.gemwallet.android.ui.theme.mainActionHeight
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.space8

enum class EmptyActionStyle { Primary, Secondary }

data class EmptyAction(val title: String, val onClick: () -> Unit, val style: EmptyActionStyle = EmptyActionStyle.Primary)

@Composable
fun EmptyStateView(title: String, modifier: Modifier = Modifier, description: String? = null, icon: Painter? = null, iconVector: ImageVector? = null, buttons: List<EmptyAction> = emptyList()) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null || iconVector != null) {
                Box(
                    modifier = Modifier
                        .size(largeIconSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.Center,
                ) {
                    if (iconVector != null) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            modifier = Modifier.size(listItemIconSize),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    } else if (icon != null) {
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            modifier = Modifier.size(listItemIconSize),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(paddingDefault))
            }

            Text(
                text = title,
                modifier = Modifier.padding(horizontal = paddingDefault),
                style = if (icon != null || iconVector != null || description != null) {
                    MaterialTheme.typography.bodyLarge
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            if (description != null) {
                Spacer(modifier = Modifier.height(space8))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = paddingDefault),
                )
            }

            if (buttons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(paddingDefault))
                FlowRow(
                    modifier = Modifier.padding(horizontal = paddingDefault),
                    horizontalArrangement = Arrangement.spacedBy(paddingSmall, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(paddingSmall),
                ) {
                    buttons.forEach { action ->
                        val colors = MaterialTheme.colorScheme
                        Button(
                            modifier = Modifier.heightIn(min = mainActionHeight),
                            shape = RoundedCornerShape(paddingDefault),
                            onClick = action.onClick,
                            colors = when (action.style) {
                                EmptyActionStyle.Primary -> ButtonDefaults.buttonColors()

                                EmptyActionStyle.Secondary -> ButtonDefaults.buttonColors(
                                    containerColor = colors.background,
                                    contentColor = colors.onSurface,
                                )
                            },
                        ) {
                            Text(action.title, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

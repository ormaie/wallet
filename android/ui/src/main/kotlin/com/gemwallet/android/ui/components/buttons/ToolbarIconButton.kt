package com.gemwallet.android.ui.components.buttons

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.gemwallet.android.ui.theme.actionIconSize
import com.gemwallet.android.ui.theme.alpha40
import com.gemwallet.android.ui.theme.smallIconSize
import com.gemwallet.android.ui.theme.space0
import com.gemwallet.android.ui.theme.space2

@Composable
fun ToolbarIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean? = null, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected == true) colors.surface else colors.onSurface
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(actionIconSize).semantics {
            role = Role.Button
            if (selected != null) this.selected = selected
        },
        shape = CircleShape,
        shadowElevation = if (enabled) space2 else space0,
        color = if (selected == true) colors.onSurface else colors.background,
        contentColor = if (enabled) tint else tint.copy(alpha = alpha40),
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.padding((actionIconSize - smallIconSize) / 2))
    }
}

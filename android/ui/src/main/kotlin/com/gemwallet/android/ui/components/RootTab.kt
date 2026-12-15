package com.gemwallet.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.gemwallet.android.ui.theme.actionIconSize
import com.gemwallet.android.ui.theme.isLightSurface
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.paddingSmall
import com.gemwallet.android.ui.theme.smallIconSize
import com.gemwallet.android.ui.theme.space2
import com.gemwallet.android.ui.theme.space24

internal val LocalRootTab = staticCompositionLocalOf { false }

@Composable
fun RootTabTheme(content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val light = base.isLightSurface
    val colors = base.copy(
        surface = if (light) Color(0xFFEFEFF2) else Color(0xFF101113),
        background = if (light) Color.White else Color(0xFF1E1F23),
        onBackground = if (light) Color(0xFF0B0B0E) else Color(0xFFFAFAFC),
        onSurface = if (light) Color(0xFF0B0B0E) else Color(0xFFFAFAFC),
        secondary = if (light) Color(0xFF71717A) else Color(0xFFA1A2AC),
    )
    CompositionLocalProvider(LocalRootTab provides true) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}

@Composable
fun RootTabPage(title: String, action: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = space24, end = paddingDefault, top = paddingDefault, bottom = paddingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(paddingSmall),
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                action()
            }
            content()
        }
    }
}

@Composable
fun RootIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.size(actionIconSize),
        shape = CircleShape,
        shadowElevation = space2,
        color = if (selected) colors.onSurface else colors.background,
        contentColor = if (selected) colors.surface else colors.onSurface,
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.padding((actionIconSize - smallIconSize) / 2))
    }
}

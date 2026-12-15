package com.gemwallet.android.features.settings.presents

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.gemwallet.android.features.settings.viewmodels.models.settingsAction
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.RootTabPage
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.components.list_item.rows
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.models.actions.SettingsAction
import com.gemwallet.android.ui.theme.paddingDefault
import com.gemwallet.android.ui.theme.space0
import uniffi.gemstone.GemGroup

@Composable
fun SettingsScene(sections: List<GemGroup>, onAction: (SettingsAction) -> Unit, scrollState: ScrollState, bottomPadding: Dp = space0) {
    RootTabPage(title = stringResource(R.string.settings_title)) {
        Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
            sections.forEach { section ->
                section.rows.forEachIndexed { index, row ->
                    val action = row.settingsAction()
                    GemListRowView(
                        row = row,
                        listPosition = ListPosition.getPosition(index, section.rows.size),
                        modifier = if (action != null) Modifier.clickable { onAction(action) } else Modifier,
                    )
                }
            }
            Spacer(Modifier.height(bottomPadding + paddingDefault))
        }
    }
}

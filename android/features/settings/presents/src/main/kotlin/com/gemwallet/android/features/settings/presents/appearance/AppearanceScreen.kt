package com.gemwallet.android.features.settings.presents.appearance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.features.settings.viewmodels.appearance.AppearanceViewModel

@Composable
fun AppearanceScreen(onCancel: () -> Unit, viewModel: AppearanceViewModel = hiltViewModel()) {
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val inlineActions by viewModel.inlineActions.collectAsStateWithLifecycle()

    AppearanceScene(
        appearance = appearance,
        inlineActions = inlineActions,
    ) { action ->
        when (action) {
            AppearanceAction.Cancel -> onCancel()
            is AppearanceAction.SetAppearance -> viewModel.setAppearance(action.appearance)
            is AppearanceAction.SetInlineActions -> viewModel.setInlineActions(action.enabled)
        }
    }
}

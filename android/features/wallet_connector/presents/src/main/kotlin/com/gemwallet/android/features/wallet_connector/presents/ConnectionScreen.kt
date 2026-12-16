package com.gemwallet.android.features.wallet_connector.presents

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gemwallet.android.features.wallet_connector.viewmodels.ConnectionViewModel
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.buttons.MainActionButton
import com.gemwallet.android.ui.components.buttons.mainActionButtonColors
import com.gemwallet.android.ui.components.list_item.GemListRowView
import com.gemwallet.android.ui.components.list_item.ListItem
import com.gemwallet.android.ui.components.list_item.listItem
import com.gemwallet.android.ui.components.list_item.property.itemsPositioned
import com.gemwallet.android.ui.components.screen.Scene
import com.gemwallet.android.ui.components.screen.rememberSnackbarState
import com.gemwallet.android.ui.models.ListPosition
import com.gemwallet.android.ui.theme.destructiveText

@Composable
fun ConnectionScreen(onCancel: () -> Unit, viewModel: ConnectionViewModel = hiltViewModel()) {
    val connectionRow by viewModel.connectionRow.collectAsStateWithLifecycle()
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val snackbar = rememberSnackbarState(message = error, iconRes = R.drawable.ic_error, onShown = viewModel::clearError)
    val isDisconnected by viewModel.isDisconnected.collectAsStateWithLifecycle()

    LaunchedEffect(isDisconnected) {
        if (isDisconnected) {
            viewModel.onDisconnectedHandled()
            onCancel()
        }
    }

    Scene(
        title = stringResource(id = R.string.wallet_connect_title),
        snackbar = snackbar,
        mainAction = {
            MainActionButton(
                title = stringResource(R.string.wallet_connect_disconnect),
                colors = mainActionButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.destructiveText,
                ),
                onClick = viewModel::disconnect,
            )
        },
        onClose = onCancel,
    ) {
        LazyColumn {
            connectionRow?.let { item { ListItem(model = it.listItem(), listPosition = ListPosition.Single) } }
            itemsPositioned(rows) { position, row -> GemListRowView(row = row, listPosition = position) }
        }
    }
}

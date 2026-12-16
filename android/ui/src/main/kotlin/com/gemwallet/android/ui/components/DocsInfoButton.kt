package com.gemwallet.android.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.gemwallet.android.ui.R
import com.gemwallet.android.ui.components.buttons.ToolbarIconButton
import com.gemwallet.android.ui.icons.AppIcons
import com.gemwallet.android.ui.open

@Composable
fun DocsInfoButton(url: String) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    ToolbarIconButton(
        icon = AppIcons.InfoOutlined,
        label = stringResource(R.string.common_learn_more),
        onClick = { uriHandler.open(context, url) },
    )
}

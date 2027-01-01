
package com.vishingshield.ai.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vishingshield.ai.R

@Composable
fun LogOutButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DangerOutlinedButton(
        text = stringResource(R.string.settings_log_out),
        icon = Icons.AutoMirrored.Outlined.Logout,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun LogOutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    DangerConfirmDialog(
        title = stringResource(R.string.settings_log_out_title),
        message = stringResource(R.string.settings_log_out_message),
        confirmText = stringResource(R.string.settings_log_out),
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

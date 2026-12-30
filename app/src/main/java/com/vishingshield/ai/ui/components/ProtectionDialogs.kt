package com.vishingshield.ai.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.LocalAppColors

/*
 نافذة تأكيد قفل الحماية. مشتركة بين كارت Protected في Home وصفحة Call protection،
 عشان الاتنين يسألوا نفس السؤال بنفس الشكل (قفل الحماية قرار حساس).
*/
@Composable
fun TurnOffProtectionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val appColors = LocalAppColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appColors.surface,
        title = {
            Text(
                text = stringResource(R.string.home_turn_off_title),
                color = appColors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.home_turn_off_message),
                color = appColors.textSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.home_turn_off_confirm),
                    color = appColors.dangerText,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = appColors.textSecondary
                )
            }
        }
    )
}

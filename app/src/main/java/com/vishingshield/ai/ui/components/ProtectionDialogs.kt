package com.vishingshield.ai.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.theme.AppColors

/*
 نافذة تأكيد قفل الحماية. مشتركة بين كارت Protected في Home وصفحة Call protection،
 عشان الاتنين يسألوا نفس السؤال بنفس الشكل (قفل الحماية قرار حساس).
 */
@Composable
fun TurnOffProtectionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = stringResource(R.string.home_turn_off_title),
                color = AppColors.TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.home_turn_off_message),
                color = AppColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.home_turn_off_confirm),
                    color = AppColors.DangerText,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = AppColors.TextSecondary
                )
            }
        }
    )
}
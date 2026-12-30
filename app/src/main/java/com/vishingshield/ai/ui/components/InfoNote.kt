package com.vishingshield.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

/*
 كارت ملاحظة صغير (أيقونة معلومات + جملة شرح). بنستخدمه في الصفحات اللي محتاجة تشرح حاجة
 بكلام بسيط (Call protection / Permissions / Privacy ...) عشان كلها تطلع بنفس الشكل.
*/
@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false
) {
    val appColors = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(
                if (isWarning) {
                    appColors.warning.copy(alpha = 0.12f)
                } else {
                    appColors.overlay.copy(alpha = 0.06f)
                }
            )
            .padding(Dimens.CardPaddingHorizontal),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (isWarning) {
                Icons.Outlined.WarningAmber
            } else {
                Icons.Outlined.Info
            },
            contentDescription = null,
            tint = if (isWarning) appColors.warning else appColors.primary,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = text,
            color = appColors.textSecondary,
            fontSize = TextSizes.Body
        )
    }
}
package com.vishingshield.ai.ui.screens.blocked

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.vishingshield.ai.model.normalizePhone
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallRecord
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.InfoNote
import com.vishingshield.ai.ui.components.displayName
import com.vishingshield.ai.ui.components.style
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

@Composable
fun BlockedNumbersScreen(
    calls: List<CallRecord>,
    blockedNumbers: Set<String>,
    blockingEnabled: Boolean,
    onEnableBlocking: () -> Unit,
    onBack: () -> Unit,
    onBlock: (String) -> Unit,
    onUnblock: (String) -> Unit
) {
    val appColors = LocalAppColors.current

    var input by rememberSaveable { mutableStateOf("") }
    val normalized = normalizePhone(input)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(title = stringResource(R.string.blocked_title), onBack = onBack)

        LazyColumn(
            modifier = Modifier.padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Dimens.ListSpacing)
        ) {
            item {
                InfoNote(text = stringResource(R.string.blocked_note))
            }

            if (!blockingEnabled) {
                item {
                    Text(
                        stringResource(R.string.blocked_off_warning),
                        color = appColors.warning,
                        fontSize = TextSizes.Body
                    )

                    Button(
                        onClick = onEnableBlocking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.blocked_enable))
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text(stringResource(R.string.blocked_add_hint)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        enabled = normalized.length in 3..15,
                        onClick = {
                            // لو الرقم موجود في المكالمات بنستخدم نفس شكله عشان ما يتكررش
                            val known = calls.firstOrNull {
                                normalizePhone(it.number) == normalized
                            }?.number

                            onBlock(
                                known ?: if (normalized.length >= 10) "+$normalized" else normalized
                            )
                            input = ""
                        }
                    ) {
                        Text(
                            stringResource(R.string.blocked_add),
                            color = appColors.primary
                        )
                    }
                }
            }

            if (blockedNumbers.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.blocked_empty),
                        color = appColors.textSecondary
                    )
                }
            }

            items(blockedNumbers.sorted(), key = { it }) { number ->
                val call = calls.firstOrNull { it.number == number }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.CardRadius))
                        .background(appColors.surface)
                        .padding(Dimens.CardPaddingHorizontal),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            number,
                            color = appColors.textPrimary,
                            fontSize = TextSizes.Title,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (call != null) {
                            Text(
                                call.reputation.displayName(),
                                color = call.reputation.style().color,
                                fontSize = TextSizes.Body
                            )
                        }
                    }

                    TextButton(onClick = { onUnblock(number) }) {
                        Text(
                            stringResource(R.string.blocked_unblock),
                            color = appColors.primary
                        )
                    }
                }
            }
        }
    }
}

package com.vishingshield.ai.ui.screens.settings.numbers

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import com.vishingshield.ai.ui.theme.VishingShieldTheme
import org.json.JSONArray
import org.json.JSONObject

private const val NUMBERS_PREFS = "my_numbers_preferences"
private const val NUMBERS_KEY = "saved_phone_numbers"

private data class PhoneNumber(
    val id: Int,
    val number: String,
    val isVerified: Boolean = false
)

private fun loadNumbers(context: Context): List<PhoneNumber> {
    val preferences = context.getSharedPreferences(
        NUMBERS_PREFS,
        Context.MODE_PRIVATE
    )

    val savedData = preferences.getString(NUMBERS_KEY, null)

    if (savedData == null) {
        return listOf(
            PhoneNumber(1, "+20 107 846 2437", true),
            PhoneNumber(2, "+20 128 856 3548", false)
        )
    }

    return try {
        val jsonArray = JSONArray(savedData)
        val result = mutableListOf<PhoneNumber>()

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)

            result.add(
                PhoneNumber(
                    id = item.getInt("id"),
                    number = item.getString("number"),
                    isVerified = item.getBoolean("isVerified")
                )
            )
        }

        result
    } catch (e: Exception) {
        emptyList()
    }
}

private fun saveNumbers(
    preferences: SharedPreferences,
    numbers: List<PhoneNumber>
) {
    val jsonArray = JSONArray()

    numbers.forEach { phone ->
        val item = JSONObject().apply {
            put("id", phone.id)
            put("number", phone.number)
            put("isVerified", phone.isVerified)
        }

        jsonArray.put(item)
    }

    preferences.edit()
        .putString(NUMBERS_KEY, jsonArray.toString())
        .apply()
}

@Composable
fun MyNumbersScreen(
    onBackClick: () -> Unit = {},
    onAddNumberClick: () -> Unit = {},
    onVerifyClick: (String) -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            NUMBERS_PREFS,
            Context.MODE_PRIVATE
        )
    }

    val numbers = remember(context) {
        mutableStateListOf<PhoneNumber>().apply {
            addAll(loadNumbers(context))
        }
    }

    var nextId by remember {
        mutableIntStateOf(
            (numbers.maxOfOrNull { it.id } ?: 0) + 1
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showVerifyDialog by remember { mutableStateOf(false) }
    var editingNumber by remember { mutableStateOf<PhoneNumber?>(null) }
    var verifyingNumberId by remember { mutableIntStateOf(-1) }

    fun persistNumbers() {
        saveNumbers(preferences, numbers.toList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.settings_my_numbers),
            onBack = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(bottom = Dimens.SectionGap),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.my_numbers_screen_count,
                        numbers.size
                    ),
                    color = appColors.textPrimary,
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = stringResource(R.string.my_numbers_screen_description),
                    color = appColors.textSecondary,
                    fontSize = TextSizes.Body,
                    lineHeight = TextSizes.Body * 1.55
                )
            }

            numbers.forEach { phone ->
                NumberCard(
                    phoneNumber = phone.number,
                    isVerified = phone.isVerified,

                    onVerifyClick = {
                        verifyingNumberId = phone.id
                        showVerifyDialog = true
                    },

                    onEditClick = {
                        editingNumber = phone
                    },

                    onDeleteClick = {
                        numbers.remove(phone)
                        persistNumbers()
                    },

                    onToggleVerification = {
                        val index = numbers.indexOfFirst {
                            it.id == phone.id
                        }

                        if (index != -1) {
                            numbers[index] = numbers[index].copy(
                                isVerified = !numbers[index].isVerified
                            )
                            persistNumbers()
                        }
                    }
                )
            }
        }

        Button(
            onClick = {
                showAddDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontal)
                .padding(top = 8.dp, bottom = 12.dp)
                .height(52.dp),
            shape = RoundedCornerShape(Dimens.CardRadius),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = appColors.primary,
                contentColor = appColors.background,
                disabledContainerColor = appColors.inputBackground,
                disabledContentColor = appColors.textSecondary
            )
        ) {
            Text(
                text = stringResource(R.string.my_numbers_screen_add_number),
                fontSize = TextSizes.SectionTitle,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }

    if (showAddDialog) {
        NumberInputDialog(
            title = stringResource(R.string.my_numbers_screen_add_title),
            initialNumber = "",
            confirmText = stringResource(R.string.my_numbers_screen_add),

            onDismiss = {
                showAddDialog = false
            },

            onConfirm = { newNumber ->
                val alreadyExists = numbers.any {
                    it.number.filter { c -> c.isDigit() } ==
                            newNumber.filter { c -> c.isDigit() }
                }

                if (alreadyExists) {
                    false
                } else {
                    numbers.add(
                        PhoneNumber(
                            id = nextId++,
                            number = newNumber
                        )
                    )

                    persistNumbers()
                    true
                }
            }
        )
    }

    editingNumber?.let { phone ->
        NumberInputDialog(
            title = stringResource(R.string.my_numbers_screen_edit_title),
            initialNumber = phone.number,
            confirmText = stringResource(R.string.my_numbers_screen_save),

            onDismiss = {
                editingNumber = null
            },

            onConfirm = { updatedNumber ->
                val index = numbers.indexOfFirst {
                    it.id == phone.id
                }

                val duplicateExists = numbers.any {
                    it.id != phone.id &&
                            it.number.filter { c -> c.isDigit() } ==
                            updatedNumber.filter { c -> c.isDigit() }
                }

                if (index != -1 && !duplicateExists) {
                    numbers[index] = phone.copy(
                        number = updatedNumber
                    )

                    persistNumbers()
                    true
                } else {
                    false
                }
            }
        )
    }

    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = {
                showVerifyDialog = false
                verifyingNumberId = -1
            },
            containerColor = appColors.surface,
            titleContentColor = appColors.textPrimary,
            textContentColor = appColors.textSecondary,

            title = {
                Text(
                    text = stringResource(R.string.my_numbers_screen_verify_title),
                    color = appColors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = stringResource(R.string.my_numbers_screen_verify_message),
                    color = appColors.textSecondary
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedNumber = numbers.firstOrNull {
                            it.id == verifyingNumberId
                        }

                        if (selectedNumber != null) {
                            onVerifyClick(selectedNumber.number)
                        }

                        showVerifyDialog = false
                        verifyingNumberId = -1
                    }
                ) {
                    Text(
                        stringResource(R.string.my_numbers_screen_confirm),
                        color = appColors.primary
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showVerifyDialog = false
                        verifyingNumberId = -1
                    }
                ) {
                    Text(
                        stringResource(R.string.my_numbers_screen_cancel),
                        color = appColors.textSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun NumberInputDialog(
    title: String,
    initialNumber: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Boolean
) {
    val appColors = LocalAppColors.current

    var number by remember(initialNumber) {
        mutableStateOf(initialNumber)
    }

    var showDuplicateError by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appColors.surface,
        titleContentColor = appColors.textPrimary,
        textContentColor = appColors.textSecondary,

        title = {
            Text(
                text = title,
                color = appColors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = number,
                    onValueChange = {
                        number = it
                        showDuplicateError = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.my_numbers_screen_phone_label))
                    },
                    placeholder = {
                        Text(stringResource(R.string.my_numbers_screen_phone_placeholder))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = appColors.textPrimary,
                        unfocusedTextColor = appColors.textPrimary,
                        focusedContainerColor = appColors.inputBackground,
                        unfocusedContainerColor = appColors.inputBackground,
                        focusedBorderColor = appColors.primary,
                        unfocusedBorderColor = appColors.textSecondary,
                        focusedLabelColor = appColors.primary,
                        unfocusedLabelColor = appColors.textSecondary,
                        focusedPlaceholderColor = appColors.textSecondary,
                        unfocusedPlaceholderColor = appColors.textSecondary,
                        cursorColor = appColors.primary
                    )
                )

                if (showDuplicateError) {
                    Text(
                        text = stringResource(R.string.my_numbers_screen_duplicate_error),
                        color = appColors.dangerText,
                        fontSize = TextSizes.Caption
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    val cleanNumber = number.trim()

                    if (cleanNumber.isNotBlank()) {
                        val success = onConfirm(cleanNumber)

                        if (success) {
                            onDismiss()
                        } else {
                            showDuplicateError = true
                        }
                    }
                },
                enabled = number.isNotBlank()
            ) {
                Text(
                    confirmText,
                    color = appColors.primary
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(R.string.my_numbers_screen_cancel),
                    color = appColors.textSecondary
                )
            }
        }
    )
}

@Composable
private fun NumberCard(
    phoneNumber: String,
    isVerified: Boolean,
    onVerifyClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onToggleVerification: () -> Unit
) {
    val appColors = LocalAppColors.current

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val statusColor = if (isVerified) {
        appColors.primary
    } else {
        appColors.warning
    }

    val statusBackground = if (isVerified) {
        appColors.protectedCard
    } else {
        appColors.dangerCard
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CardRadius),
        colors = CardDefaults.cardColors(
            containerColor = appColors.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .padding(
                    horizontal = Dimens.CardPaddingHorizontal,
                    vertical = Dimens.CardPaddingVertical
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                Dimens.CardInnerGap / 2
            )
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.LeadingIconSize)
                    .background(
                        statusBackground,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVerified) {
                        Icons.Outlined.VerifiedUser
                    } else {
                        Icons.Outlined.Security
                    },
                    contentDescription = stringResource(
                        if (isVerified) {
                            R.string.my_numbers_screen_verified_content_description
                        } else {
                            R.string.my_numbers_screen_not_verified_content_description
                        }
                    ),
                    tint = statusColor,
                    modifier = Modifier.size(Dimens.LeadingGlyphSize)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = phoneNumber,
                    color = appColors.textPrimary,
                    fontSize = TextSizes.Title,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBackground
                ) {
                    Text(
                        text = stringResource(
                            if (isVerified) {
                                R.string.my_numbers_screen_verified
                            } else {
                                R.string.my_numbers_screen_not_verified
                            }
                        ),
                        color = statusColor,
                        fontSize = TextSizes.Caption,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            if (!isVerified) {
                OutlinedButton(
                    onClick = onVerifyClick,
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(Dimens.TileRadius),
                    contentPadding = PaddingValues(
                        horizontal = 10.dp,
                        vertical = 4.dp
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = appColors.primary
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = appColors.primary
                    )
                ) {
                    Text(
                        stringResource(R.string.my_numbers_screen_verify),
                        fontSize = TextSizes.Caption,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box {
                IconButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Text(
                        "⋮",
                        color = appColors.textSecondary,
                        fontSize = 24.sp
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    },
                    modifier = Modifier.background(appColors.surface)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.my_numbers_screen_edit),
                                color = appColors.textPrimary
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (isVerified) {
                                        R.string.my_numbers_screen_mark_not_verified
                                    } else {
                                        R.string.my_numbers_screen_mark_verified
                                    }
                                ),
                                color = appColors.primary
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleVerification()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.my_numbers_screen_delete),
                                color = appColors.dangerText
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}

@Preview(
    name = "My Numbers",
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
fun MyNumbersPreview() {
    VishingShieldTheme(darkTheme = true) {
        MyNumbersScreen()
    }
}

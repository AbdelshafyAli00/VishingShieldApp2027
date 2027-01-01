
package com.vishingshield.ai.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.formatBirthDate
import com.vishingshield.ai.model.sampleProfile
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.ProfileAvatar
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/*
 * Edit Profile screen.
 *
 * - Allows editing the profile photo, name, phone, email, birth date, and location.
 * - Save validates the required fields and email format.
 * - Back returns without saving.
 * - The updated profile is returned through onSave.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    profile: UserProfile = sampleProfile,
    onBack: () -> Unit = {},
    onSave: (UserProfile) -> Unit = {},
    onChangePhoto: () -> Unit = {},
    onRemovePhoto: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    var fullName by rememberSaveable {
        mutableStateOf(profile.fullName)
    }

    var phone by rememberSaveable {
        mutableStateOf(profile.phone)
    }

    var email by rememberSaveable {
        mutableStateOf(profile.email)
    }

    var location by rememberSaveable {
        mutableStateOf(profile.location.orEmpty())
    }

    var dateOfBirth by rememberSaveable {
        mutableStateOf(profile.dateOfBirth)
    }

    var showDatePicker by rememberSaveable {
        mutableStateOf(false)
    }

    var triedToSave by rememberSaveable {
        mutableStateOf(false)
    }

    val nameOk = fullName.isNotBlank()
    val phoneOk = phone.isNotBlank()

    val emailOk = email.isNotBlank() &&
            email.trim().matches(EMAIL_REGEX)

    val allOk = nameOk && phoneOk && emailOk

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.profile_edit_title),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(
                Dimens.CardInnerGap
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile photo
            Box(
                modifier = Modifier.size(100.dp)
            ) {
                ProfileAvatar(
                    profile = profile,
                    size = 100.dp,
                    textSize = 36.sp,
                    accent = appColors.primary
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(appColors.primary)
                        .clickable(
                            role = Role.Button,
                            onClick = onChangePhoto
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = stringResource(
                            R.string.cd_change_photo
                        ),
                        tint = appColors.background,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (profile.photoPath != null) {
                TextButton(
                    onClick = onRemovePhoto
                ) {
                    Text(
                        text = stringResource(R.string.profile_remove_photo),
                        color = appColors.dangerText,
                        fontSize = TextSizes.Link
                    )
                }
            }

            // Full name
            ProfileField(
                value = fullName,
                onValueChange = {
                    fullName = it
                },
                labelRes = R.string.profile_full_name,
                error = if (triedToSave && !nameOk) {
                    R.string.profile_error_required
                } else {
                    null
                }
            )

            // Phone number
            ProfileField(
                value = phone,
                onValueChange = {
                    phone = it
                },
                labelRes = R.string.profile_phone_number,
                keyboardType = KeyboardType.Phone,
                error = if (triedToSave && !phoneOk) {
                    R.string.profile_error_required
                } else {
                    null
                }
            )

            // Email
            ProfileField(
                value = email,
                onValueChange = {
                    email = it
                },
                labelRes = R.string.profile_email_address,
                keyboardType = KeyboardType.Email,
                error = when {
                    !triedToSave -> null
                    email.isBlank() -> R.string.profile_error_required
                    !emailOk -> R.string.profile_error_email
                    else -> null
                }
            )

            // Date of birth
            Box {
                ProfileField(
                    value = formatBirthDate(dateOfBirth).orEmpty(),
                    onValueChange = {},
                    labelRes = R.string.profile_date_of_birth,
                    readOnly = true,
                    trailing = {
                        if (dateOfBirth != null) {
                            TextButton(
                                onClick = {
                                    dateOfBirth = null
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_clear),
                                    color = appColors.primary
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = appColors.primary
                            )
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = 72.dp)
                        .clickable(
                            role = Role.Button
                        ) {
                            showDatePicker = true
                        }
                )
            }

            // Location
            ProfileField(
                value = location,
                onValueChange = {
                    location = it
                },
                labelRes = R.string.profile_location
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )
        }

        // Save button
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(
                    horizontal = Dimens.ScreenHorizontal,
                    vertical = Dimens.CardInnerGap
                )
        ) {
            SaveButton(
                enabled = true,
                onClick = {
                    if (allOk) {
                        onSave(
                            profile.copy(
                                fullName = fullName.trim(),
                                phone = phone.trim(),
                                email = email.trim(),
                                dateOfBirth = dateOfBirth,
                                location = location.trim().ifBlank {
                                    null
                                }
                            )
                        )
                    } else {
                        triedToSave = true
                    }
                }
            )
        }
    }

    // Date picker dialog
    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateOfBirth?.let { iso ->
                runCatching {
                    LocalDate.parse(iso)
                        .atStartOfDay(ZoneOffset.UTC)
                        .toInstant()
                        .toEpochMilli()
                }.getOrNull()
            }
        )

        val pickerColors = DatePickerDefaults.colors(
            containerColor = appColors.surface,
            titleContentColor = appColors.textSecondary,
            headlineContentColor = appColors.textPrimary,
            weekdayContentColor = appColors.textSecondary,
            subheadContentColor = appColors.textSecondary,
            yearContentColor = appColors.textPrimary,
            currentYearContentColor = appColors.primary,
            selectedYearContentColor = appColors.background,
            selectedYearContainerColor = appColors.primary,
            dayContentColor = appColors.textPrimary,
            selectedDayContentColor = appColors.background,
            selectedDayContainerColor = appColors.primary,
            todayContentColor = appColors.primary,
            todayDateBorderColor = appColors.primary
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            colors = pickerColors,
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            dateOfBirth = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_ok),
                        color = appColors.primary
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = appColors.primary
                    )
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = pickerColors
            )
        }
    }
}

// ============================================================
// Email validation
// ============================================================

private val EMAIL_REGEX = Regex(
    "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"
)

// ============================================================
// Reusable profile field
// ============================================================

@Composable
private fun ProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    readOnly: Boolean = false,
    error: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val appColors = LocalAppColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        singleLine = true,
        isError = error != null,
        label = {
            Text(
                text = stringResource(labelRes)
            )
        },
        supportingText = error?.let {
            {
                Text(
                    text = stringResource(it)
                )
            }
        },
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        shape = RoundedCornerShape(Dimens.CardRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = appColors.textPrimary,
            unfocusedTextColor = appColors.textPrimary,
            errorTextColor = appColors.textPrimary,
            focusedContainerColor = appColors.inputBackground,
            unfocusedContainerColor = appColors.inputBackground,
            errorContainerColor = appColors.inputBackground,
            focusedBorderColor = appColors.primary,
            unfocusedBorderColor = appColors.textSecondary.copy(
                alpha = 0.4f
            ),
            errorBorderColor = appColors.dangerText,
            focusedLabelColor = appColors.primary,
            unfocusedLabelColor = appColors.textSecondary,
            errorLabelColor = appColors.dangerText,
            cursorColor = appColors.primary,
            errorCursorColor = appColors.dangerText,
            errorSupportingTextColor = appColors.dangerText
        )
    )
}

// ============================================================
// Save button
// ============================================================

@Composable
private fun SaveButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val shape = RoundedCornerShape(Dimens.CardRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(
                if (enabled) {
                    appColors.primary
                } else {
                    appColors.surface
                }
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.profile_save),
            color = appColors.background,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )
    }
}

// ============================================================
// Preview
// ============================================================

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun EditProfilePreview() {
    EditProfileScreen()
}

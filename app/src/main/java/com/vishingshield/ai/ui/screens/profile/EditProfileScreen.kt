package com.vishingshield.ai.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.formatBirthDate
import com.vishingshield.ai.model.sampleProfile
import com.vishingshield.ai.ui.components.ProfileAvatar
import com.vishingshield.ai.ui.theme.AppColors
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.TextSizes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/*
 ============================================================
 صفحة تعديل البروفايل: الصورة + الاسم والرقم والإيميل وتاريخ الميلاد والمكان.
 Save بيتفعّل بس لما البيانات صح (اسم ورقم مش فاضيين، وإيميل شكله سليم).
 Back بيرجّع من غير حفظ.
 stateless: بتاخد البروفايل الحالي وبترجّع النسخة الجديدة عن طريق onSave.
 ============================================================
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
    // rememberSaveable: اللي كتبتيه ما يضيعش لو الشاشة اتلفت
    var fullName by rememberSaveable { mutableStateOf(profile.fullName) }
    var phone by rememberSaveable { mutableStateOf(profile.phone) }
    var email by rememberSaveable { mutableStateOf(profile.email) }
    var location by rememberSaveable { mutableStateOf(profile.location.orEmpty()) }
    var dateOfBirth by rememberSaveable { mutableStateOf(profile.dateOfBirth) }   // "2000-05-21" أو null
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    // الأخطاء بتظهر بعد ما المستخدم يحاول يحفظ، مش وهو لسه بيكتب
    var triedToSave by rememberSaveable { mutableStateOf(false) }

    val nameOk = fullName.isNotBlank()
    val phoneOk = phone.isNotBlank()
    val emailOk = email.isNotBlank() && email.trim().matches(EMAIL_REGEX)
    val allOk = nameOk && phoneOk && emailOk

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .imePadding()
    ) {
        // الهيدر: سهم رجوع + العنوان
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = Dimens.ScreenHorizontal, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = AppColors.TextPrimary
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.profile_edit_title),
                color = AppColors.TextPrimary,
                fontSize = TextSizes.ScreenTitle,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Dimens.CardInnerGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // الصورة + زرار الكاميرا + مسح الصورة
            Box(modifier = Modifier.size(100.dp)) {
                ProfileAvatar(profile = profile, size = 100.dp, textSize = 36.sp, accent = AppColors.Teal)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AppColors.Teal)
                        .clickable(role = Role.Button, onClick = onChangePhoto),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = stringResource(R.string.cd_change_photo),
                        tint = AppColors.Background,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (profile.photoPath != null) {
                TextButton(onClick = onRemovePhoto) {
                    Text(
                        text = stringResource(R.string.profile_remove_photo),
                        color = AppColors.DangerText,
                        fontSize = TextSizes.Link
                    )
                }
            }

            ProfileField(
                value = fullName,
                onValueChange = { fullName = it },
                labelRes = R.string.profile_full_name,
                error = if (triedToSave && !nameOk) R.string.profile_error_required else null
            )
            ProfileField(
                value = phone,
                onValueChange = { phone = it },
                labelRes = R.string.profile_phone_number,
                keyboardType = KeyboardType.Phone,
                error = if (triedToSave && !phoneOk) R.string.profile_error_required else null
            )
            ProfileField(
                value = email,
                onValueChange = { email = it },
                labelRes = R.string.profile_email_address,
                keyboardType = KeyboardType.Email,
                error = when {
                    !triedToSave -> null
                    email.isBlank() -> R.string.profile_error_required
                    !emailOk -> R.string.profile_error_email
                    else -> null
                }
            )

            // تاريخ الميلاد: بيفتح تقويم (مش كتابة)، وفيه زرار لمسحه
            Box {
                ProfileField(
                    value = formatBirthDate(dateOfBirth).orEmpty(),
                    onValueChange = {},
                    labelRes = R.string.profile_date_of_birth,
                    readOnly = true,
                    trailing = {
                        if (dateOfBirth != null) {
                            TextButton(onClick = { dateOfBirth = null }) {
                                Text(
                                    text = stringResource(R.string.profile_clear),
                                    color = AppColors.Teal
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = AppColors.Teal
                            )
                        }
                    }
                )
                // طبقة شفافة فوق الخانة عشان الضغطة تفتح التقويم (الخانة نفسها readOnly)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = 72.dp)
                        .clickable(role = Role.Button) { showDatePicker = true }
                )
            }

            ProfileField(
                value = location,
                onValueChange = { location = it },
                labelRes = R.string.profile_location
            )
            Spacer(Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ScreenHorizontal, vertical = Dimens.CardInnerGap)
        ) {
            SaveButton(
                enabled = true,    // دايماً قابل للضغط: لو فيه خطأ بنوضحه بدل ما نخلي الزرار ميت
                onClick = {
                    if (allOk) {
                        onSave(
                            profile.copy(
                                fullName = fullName.trim(),
                                phone = phone.trim(),
                                email = email.trim(),
                                dateOfBirth = dateOfBirth,
                                location = location.trim().ifBlank { null }
                            )
                        )
                    } else {
                        triedToSave = true
                    }
                }
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateOfBirth?.let { iso ->
                runCatching {
                    LocalDate.parse(iso).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                }.getOrNull()
            }
        )
        val pickerColors = DatePickerDefaults.colors(
            containerColor = AppColors.Card,
            titleContentColor = AppColors.TextSecondary,
            headlineContentColor = AppColors.TextPrimary,
            weekdayContentColor = AppColors.TextSecondary,
            subheadContentColor = AppColors.TextSecondary,
            yearContentColor = AppColors.TextPrimary,
            currentYearContentColor = AppColors.Teal,
            selectedYearContentColor = AppColors.Background,
            selectedYearContainerColor = AppColors.Teal,
            dayContentColor = AppColors.TextPrimary,
            selectedDayContentColor = AppColors.Background,
            selectedDayContainerColor = AppColors.Teal,
            todayContentColor = AppColors.Teal,
            todayDateBorderColor = AppColors.Teal
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = pickerColors,
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        dateOfBirth = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.profile_ok), color = AppColors.Teal) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel), color = AppColors.Teal)
                }
            }
        ) {
            DatePicker(state = pickerState, colors = pickerColors)
        }
    }
}

// إيميل بسيط: حاجة@حاجة.حاجة (مش بنحاول نغطي كل الحالات)
private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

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
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        readOnly = readOnly,
        singleLine = true,
        isError = error != null,
        label = { Text(stringResource(labelRes)) },
        supportingText = error?.let { { Text(stringResource(it)) } },
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(Dimens.CardRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AppColors.TextPrimary,
            unfocusedTextColor = AppColors.TextPrimary,
            errorTextColor = AppColors.TextPrimary,
            focusedContainerColor = AppColors.Card,
            unfocusedContainerColor = AppColors.Card,
            errorContainerColor = AppColors.Card,
            focusedBorderColor = AppColors.Teal,
            unfocusedBorderColor = AppColors.TextSecondary.copy(alpha = 0.4f),
            errorBorderColor = AppColors.DangerText,
            focusedLabelColor = AppColors.Teal,
            unfocusedLabelColor = AppColors.TextSecondary,
            errorLabelColor = AppColors.DangerText,
            cursorColor = AppColors.Teal,
            errorCursorColor = AppColors.DangerText,
            errorSupportingTextColor = AppColors.DangerText
        )
    )
}

@Composable
private fun SaveButton(enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.CardRadius)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(if (enabled) AppColors.Teal else AppColors.Card)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.profile_save),
            color = AppColors.Background,
            fontSize = TextSizes.CardTitle,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun EditProfilePreview() {
    EditProfileScreen()
}
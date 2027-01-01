
package com.vishingshield.ai.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.R
import com.vishingshield.ai.model.CallStats
import com.vishingshield.ai.model.UserProfile
import com.vishingshield.ai.model.formatBirthDate
import com.vishingshield.ai.model.sampleProfile
import com.vishingshield.ai.ui.components.DetailHeader
import com.vishingshield.ai.ui.components.GroupTitle
import com.vishingshield.ai.ui.components.LogOutButton
import com.vishingshield.ai.ui.components.LogOutDialog
import com.vishingshield.ai.ui.components.ProfileAvatar
import com.vishingshield.ai.ui.theme.Dimens
import com.vishingshield.ai.ui.theme.LocalAppColors
import com.vishingshield.ai.ui.theme.TextSizes

// ============================================================
// Profile screen
// ============================================================

@Composable
fun ProfileScreen(
    profile: UserProfile = sampleProfile,
    stats: CallStats = CallStats(),
    analysisScores: List<Int> = emptyList(),
    isProtected: Boolean = true,
    onBack: () -> Unit = {},
    onEdit: () -> Unit = {},
    onChangePhoto: () -> Unit = {},
    onLogOut: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    var showLogOutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.background)
            .statusBarsPadding()
    ) {
        DetailHeader(
            title = stringResource(R.string.profile_title),
            onBack = onBack
        ) {
            TextButton(
                onClick = onEdit
            ) {
                Text(
                    text = stringResource(R.string.profile_edit),
                    color = appColors.primary,
                    fontSize = TextSizes.SectionTitle,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(
                Dimens.CardInnerGap
            )
        ) {
            ProfileHeroCard(
                profile = profile,
                isProtected = isProtected,
                onChangePhoto = onChangePhoto
            )

            StatsRow(
                stats = stats
            )

            AnalysisStatsRow(
                scores = analysisScores
            )

            PersonalInfoSection(
                profile = profile,
                onEdit = onEdit
            )
        }

        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(
                    horizontal = Dimens.ScreenHorizontal,
                    vertical = Dimens.CardInnerGap
                )
        ) {
            LogOutButton(
                onClick = {
                    showLogOutDialog = true
                }
            )
        }
    }

    if (showLogOutDialog) {
        LogOutDialog(
            onConfirm = {
                showLogOutDialog = false
                onLogOut()
            },
            onDismiss = {
                showLogOutDialog = false
            }
        )
    }
}

// ============================================================
// Profile hero card
// ============================================================

@Composable
private fun ProfileHeroCard(
    profile: UserProfile,
    isProtected: Boolean,
    onChangePhoto: () -> Unit
) {
    val appColors = LocalAppColors.current
    val shape = RoundedCornerShape(Dimens.CardRadius)

    val statusColor = if (isProtected) {
        appColors.primary
    } else {
        appColors.dangerText
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isProtected) {
                    appColors.protectedCard
                } else {
                    appColors.dangerCard
                }
            )
            .border(
                1.dp,
                statusColor.copy(alpha = 0.6f),
                shape
            )
            .padding(
                vertical = 24.dp,
                horizontal = Dimens.CardInnerGap
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(100.dp)
        ) {
            ProfileAvatar(
                profile = profile,
                size = 100.dp,
                textSize = 36.sp,
                accent = statusColor
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(statusColor)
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

        Text(
            text = profile.fullName.ifBlank {
                stringResource(R.string.profile_add_name)
            },
            color = if (profile.fullName.isBlank()) {
                statusColor
            } else {
                appColors.textPrimary
            },
            fontSize = TextSizes.HeroTitle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = profile.phone.ifBlank {
                stringResource(R.string.profile_add_phone)
            },
            color = if (profile.phone.isBlank()) {
                statusColor
            } else {
                appColors.textSecondary
            },
            fontSize = TextSizes.SectionTitle,
            modifier = Modifier.padding(top = 2.dp)
        )

        Row(
            modifier = Modifier
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(statusColor.copy(alpha = 0.15f))
                .border(
                    1.dp,
                    statusColor.copy(alpha = 0.6f),
                    RoundedCornerShape(50)
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isProtected) {
                    Icons.Outlined.GppGood
                } else {
                    Icons.Outlined.GppMaybe
                },
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(20.dp)
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text(
                text = stringResource(
                    if (isProtected) {
                        R.string.home_protected
                    } else {
                        R.string.home_not_protected
                    }
                ),
                color = statusColor,
                fontSize = TextSizes.Link,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ============================================================
// Call statistics
// ============================================================

@Composable
private fun StatsRow(
    stats: CallStats
) {
    val appColors = LocalAppColors.current

    Text(
        text = stringResource(R.string.profile_group_numbers),
        color = appColors.textPrimary,
        fontSize = TextSizes.Body
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(
            Dimens.ListSpacing
        )
    ) {
        StatCard(
            value = stats.checked,
            labelRes = R.string.profile_stat_calls,
            modifier = Modifier.weight(1f)
        )

        StatCard(
            value = stats.suspicious,
            labelRes = R.string.profile_stat_scams,
            modifier = Modifier.weight(1f)
        )

        StatCard(
            value = stats.blocked,
            labelRes = R.string.profile_stat_blocked,
            modifier = Modifier.weight(1f)
        )
    }
}

// ============================================================
// Analysis statistics
// ============================================================

@Composable
private fun AnalysisStatsRow(
    scores: List<Int>
) {
    val appColors = LocalAppColors.current

    Text(
        text = stringResource(
            R.string.profile_group_analysis,
            scores.size
        ),
        color = appColors.textPrimary,
        fontSize = TextSizes.Body
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(
            Dimens.ListSpacing
        )
    ) {
        StatCard(
            value = scores.count { it < 40 },
            labelRes = R.string.result_low,
            modifier = Modifier.weight(1f)
        )

        StatCard(
            value = scores.count { it in 40..69 },
            labelRes = R.string.result_medium,
            modifier = Modifier.weight(1f)
        )

        StatCard(
            value = scores.count { it >= 70 },
            labelRes = R.string.result_high,
            modifier = Modifier.weight(1f)
        )
    }
}

// ============================================================
// Reusable statistics card
// ============================================================

@Composable
private fun StatCard(
    value: Int,
    labelRes: Int,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.CardRadius))
            .background(appColors.surface)
            .padding(
                vertical = 14.dp,
                horizontal = 8.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            color = appColors.textPrimary,
            fontSize = TextSizes.ScreenTitle,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(labelRes),
            color = appColors.textSecondary,
            fontSize = TextSizes.Caption,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ============================================================
// Personal information section
// ============================================================

@Composable
private fun PersonalInfoSection(
    profile: UserProfile,
    onEdit: () -> Unit
) {
    Column {
        GroupTitle(
            stringResource(R.string.profile_personal_information)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dimens.CardRadius))
                .background(LocalAppColors.current.surface)
                .padding(horizontal = Dimens.CardInnerGap)
        ) {
            InfoRow(
                icon = Icons.Outlined.Email,
                labelRes = R.string.profile_email_address,
                value = profile.email,
                emptyHintRes = R.string.profile_add_email,
                onClick = onEdit
            )

            RowDivider()

            InfoRow(
                icon = Icons.Outlined.CalendarMonth,
                labelRes = R.string.profile_date_of_birth,
                value = formatBirthDate(profile.dateOfBirth),
                emptyHintRes = R.string.profile_add_dob,
                onClick = onEdit
            )

            RowDivider()

            InfoRow(
                icon = Icons.Outlined.LocationOn,
                labelRes = R.string.profile_location,
                value = profile.location,
                emptyHintRes = R.string.profile_add_location,
                onClick = onEdit
            )
        }
    }
}

// ============================================================
// Personal information row
// ============================================================

@Composable
private fun InfoRow(
    icon: ImageVector,
    labelRes: Int,
    value: String?,
    emptyHintRes: Int? = null,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current

    val isEmpty = value.isNullOrBlank() &&
            emptyHintRes != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = appColors.primary,
            modifier = Modifier.size(Dimens.LeadingGlyphSize)
        )

        Spacer(
            modifier = Modifier.width(Dimens.CardInnerGap)
        )

        Column {
            Text(
                text = stringResource(labelRes),
                color = appColors.textSecondary,
                fontSize = TextSizes.Body
            )

            Text(
                text = if (isEmpty) {
                    stringResource(emptyHintRes!!)
                } else {
                    value.orEmpty()
                },
                color = if (isEmpty) {
                    appColors.primary
                } else {
                    appColors.textPrimary
                },
                fontSize = TextSizes.Title,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// ============================================================
// Divider
// ============================================================

@Composable
private fun RowDivider() {
    val appColors = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                appColors.overlay.copy(alpha = 0.06f)
            )
    )
}

// ============================================================
// Previews
// ============================================================

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun ProfilePreview() {
    ProfileScreen()
}

@Preview(
    showBackground = true,
    widthDp = 412,
    heightDp = 917
)
@Composable
private fun ProfileNotProtectedPreview() {
    ProfileScreen(
        isProtected = false
    )
}

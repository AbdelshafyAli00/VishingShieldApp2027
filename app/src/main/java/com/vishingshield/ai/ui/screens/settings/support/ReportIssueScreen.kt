package com.vishingshield.ai.ui.screens.settings.support

import androidx.compose.runtime.Composable
import com.vishingshield.ai.ui.theme.themed
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ReportBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val ReportCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val ReportTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val ReportWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val ReportMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }
private val ReportBorder: Color
    @Composable get() = themed(Color(0xFF405477)) { inputBackground }
private val ReportError: Color
    @Composable get() = themed(Color(0xFFFF929B)) { dangerText }

private val issueTypeLabels = listOf(
    R.string.issue_type_detection,
    R.string.issue_type_notifications,
    R.string.issue_type_account,
    R.string.issue_type_other
)

@Composable
fun ReportIssueScreen(
    onBackClick: () -> Unit = {},
    onSubmitClick: () -> Unit = {},
    showFailureState: Boolean = false
) {
    val issueTypes = issueTypeLabels.map { stringResource(it) }
    val failureType = stringResource(R.string.issue_type_detection)

    var selectedType by remember {
        mutableStateOf(if (showFailureState) failureType else "")
    }

    var subject by remember {
        mutableStateOf(
            if (showFailureState) "App missed a scam call" else ""
        )
    }

    var description by remember {
        mutableStateOf(
            if (showFailureState)
                "The app did not warn me about a suspicious call."
            else ""
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReportBackground)
            .padding(horizontal = 20.dp)
    ) {

        // Header
        Row(
            modifier = Modifier.padding(top = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = ReportWhite
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = stringResource(R.string.contact_report_title),
                    color = ReportWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.contact_subtitle),
                    color = ReportMuted,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Scrollable form
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // Information banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = themed(Color(0xFF19334A)) { protectedCard },
                border = BorderStroke(
                    1.dp,
                    ReportTurquoise.copy(alpha = 0.25f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 15.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                ReportTurquoise.copy(alpha = 0.12f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = ReportTurquoise,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(13.dp))

                    Text(
                        text = stringResource(R.string.issue_intro),
                        color = ReportMuted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Issue Type
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.issue_type_label),
                    color = ReportMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.issue_required),
                    color = ReportMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(9.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IssueTypeChip(
                        text = issueTypes[0],
                        selected = selectedType == issueTypes[0],
                        onClick = { selectedType = issueTypes[0] }
                    )

                    IssueTypeChip(
                        text = issueTypes[1],
                        selected = selectedType == issueTypes[1],
                        onClick = { selectedType = issueTypes[1] }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IssueTypeChip(
                        text = issueTypes[2],
                        selected = selectedType == issueTypes[2],
                        onClick = { selectedType = issueTypes[2] }
                    )

                    IssueTypeChip(
                        text = issueTypes[3],
                        selected = selectedType == issueTypes[3],
                        onClick = { selectedType = issueTypes[3] }
                    )
                }
            }

            Spacer(modifier = Modifier.height(17.dp))

            // Subject
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.issue_subject),
                    color = ReportMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.issue_required),
                    color = ReportMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                placeholder = {
                    Text(
                        stringResource(R.string.issue_subject_hint),
                        color = ReportMuted.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(13.dp),
                colors = reportTextFieldColors()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.issue_description),
                    color = ReportMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.issue_required),
                    color = ReportMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box {
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        if (it.length <= 500) description = it
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    placeholder = {
                        Text(
                            stringResource(R.string.issue_description_hint),
                            color = ReportMuted.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    },
                    shape = RoundedCornerShape(13.dp),
                    colors = reportTextFieldColors()
                )

                Text(
                    text = "${description.length} / 500",
                    color = ReportMuted,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 9.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Screenshot upload area
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.issue_screenshot),
                    color = ReportMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.issue_optional),
                    color = ReportMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(14.dp),
                color = themed(Color(0xFF192A45)) { inset },
                border = BorderStroke(
                    1.dp,
                    ReportBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Upload,
                        contentDescription = null,
                        tint = ReportTurquoise,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = stringResource(R.string.issue_upload),
                        color = ReportTurquoise,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        // Bottom action area
        if (showFailureState) {

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(13.dp),
                color = themed(Color(0xFF332B40)) { dangerCard },
                border = BorderStroke(
                    1.dp,
                    ReportError.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = ReportError,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.issue_send_failed),
                        color = themed(Color(0xFFFFC7CB)) { dangerText },
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(bottom = 2.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ReportTurquoise,
                    contentColor = ReportBackground
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = stringResource(R.string.issue_try_again),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            val isFormComplete =
                selectedType.isNotBlank() &&
                        subject.isNotBlank() &&
                        description.isNotBlank()

            Text(
                text = if (isFormComplete)
                    stringResource(R.string.issue_ready)
                else
                    stringResource(R.string.issue_incomplete),
                color = ReportMuted,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 9.dp)
            )

            Button(
                onClick = onSubmitClick,
                enabled = isFormComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(bottom = 2.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = themed(Color(0xFF344A73)) { inputBackground },
                    disabledContentColor = ReportMuted
                )
            ) {
                Text(
                    text = stringResource(R.string.issue_submit),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun IssueTypeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected)
            themed(Color(0xFF194C55)) { protectedCard }
        else
            ReportCard,
        border = BorderStroke(
            1.dp,
            if (selected) ReportTurquoise else ReportBorder
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 10.dp
            ),
            color = if (selected) ReportTurquoise else ReportWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun reportTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = ReportCard,
        unfocusedContainerColor = ReportCard,
        focusedBorderColor = ReportTurquoise,
        unfocusedBorderColor = ReportBorder,
        focusedTextColor = ReportWhite,
        unfocusedTextColor = ReportWhite,
        cursorColor = ReportTurquoise
    )

@Preview(showBackground = true, name = "Report - Empty")
@Composable
private fun ReportIssueEmptyPreview() {
    ReportIssueScreen()
}

@Preview(showBackground = true, name = "Report - Failed")
@Composable
private fun ReportIssueFailedPreview() {
    ReportIssueScreen(showFailureState = true)
}
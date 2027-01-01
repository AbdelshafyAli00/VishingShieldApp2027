package com.vishingshield.ai.ui.screens.settings.support

import androidx.compose.runtime.Composable
import com.vishingshield.ai.ui.theme.themed
import com.vishingshield.ai.R
import androidx.compose.ui.res.stringResource
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val ContactBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val ContactCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val ContactTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val ContactWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val ContactMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }

private const val SUPPORT_EMAIL = "support@example.com"

@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit = {},
    onReportIssueClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ContactBackground)
    ) {

        // Main scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 28.dp,
                    bottom = 110.dp
                )
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.common_back),
                        tint = ContactWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(R.string.contact_title),
                        color = ContactWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(R.string.contact_subtitle),
                        color = ContactMuted,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Support Icon
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(98.dp)
                    .background(
                        themed(Color(0xFF1D4050)) { protectedCard },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HeadsetMic,
                    contentDescription = stringResource(R.string.contact_support_cd),
                    tint = ContactTurquoise,
                    modifier = Modifier.size(43.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Help Title
            Text(
                text = stringResource(R.string.contact_help_title),
                color = ContactWhite,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.contact_help_body),
                color = ContactMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Email Support Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ContactCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    themed(Color(0xFF28536A)) { protectedCard },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = ContactTurquoise,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = stringResource(R.string.contact_email_title),
                                color = ContactWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = stringResource(R.string.contact_email_sub),
                                color = ContactMuted,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Email Address and Copy Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                ContactBackground.copy(alpha = 0.55f),
                                RoundedCornerShape(13.dp)
                            )
                            .clickable {
                                clipboardManager.setText(
                                    AnnotatedString(SUPPORT_EMAIL)
                                )
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.contact_email_copied),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(
                                horizontal = 15.dp,
                                vertical = 15.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SUPPORT_EMAIL,
                            color = ContactWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.contact_copy_cd),
                            tint = ContactTurquoise,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Send Email Button
                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_SENDTO,
                                Uri.parse("mailto:$SUPPORT_EMAIL")
                            )

                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.contact_no_app),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ContactTurquoise,
                            contentColor = ContactBackground
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            modifier = Modifier.size(21.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = stringResource(R.string.contact_send),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Report an Issue Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onReportIssueClick()
                    },
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ContactCard
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                themed(Color(0xFF51465C)) { inputBackground },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = themed(Color(0xFFFFB66D)) { warning },
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.contact_report_title),
                            color = ContactWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = stringResource(R.string.contact_report_sub),
                            color = ContactMuted,
                            fontSize = 13.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.contact_report_cd),
                        tint = ContactMuted,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        // Security Notice - Fixed at the bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 8.dp
                )
                .background(
                    themed(Color(0xFF193449)) { protectedCard },
                    RoundedCornerShape(14.dp)
                )
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = null,
                tint = ContactTurquoise,
                modifier = Modifier.size(19.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = stringResource(R.string.contact_warning),
                color = ContactMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactUsScreenPreview() {
    ContactUsScreen()
}
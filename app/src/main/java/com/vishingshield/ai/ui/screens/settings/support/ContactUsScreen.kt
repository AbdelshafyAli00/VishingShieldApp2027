
package com.vishingshield.ai.ui.screens.settings.support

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

private val ContactBackground = Color(0xFF141F3B)
private val ContactCard = Color(0xFF24365F)
private val ContactTurquoise = Color(0xFF4EE1C2)
private val ContactWhite = Color(0xFFFFFFFF)
private val ContactMuted = Color(0xFFA9B9D0)

private const val SUPPORT_EMAIL = "support@example.com"

@Composable
fun ContactUsScreen(
    onBackClick: () -> Unit = {},
    onReportIssueClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var showReportDialog by remember {
        mutableStateOf(false)
    }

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
                        contentDescription = "Back",
                        tint = ContactWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Contact Us",
                        color = ContactWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "We're here to help",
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
                        Color(0xFF1D4050),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HeadsetMic,
                    contentDescription = "Support",
                    tint = ContactTurquoise,
                    modifier = Modifier.size(43.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Help Title
            Text(
                text = "How can we help?",
                color = ContactWhite,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Questions or feedback about Vishing Shield? We'd love to hear from you.",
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
                                    Color(0xFF28536A),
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
                                text = "Email Support",
                                color = ContactWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Our official support email",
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
                                    "Email copied",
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
                            contentDescription = "Copy email",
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
                                    "No email app found on this device",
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
                            text = "Send an Email",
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
                        showReportDialog = true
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
                                Color(0xFF51465C),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFFFB66D),
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Report an Issue",
                            color = ContactWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Found a problem? Let us know.",
                            color = ContactMuted,
                            fontSize = 13.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Open report",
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
                    Color(0xFF193449),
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
                text = "Our team will never ask for your passwords, PINs, or verification codes.",
                color = ContactMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }

    // Report Issue Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = {
                showReportDialog = false
            },
            containerColor = ContactCard,
            title = {
                Text(
                    text = "Report an Issue",
                    color = ContactWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "The issue reporting feature will be connected when the support system is implemented.",
                    color = ContactMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReportDialog = false
                        onReportIssueClick()
                    }
                ) {
                    Text(
                        text = "OK",
                        color = ContactTurquoise
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showReportDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = ContactMuted
                    )
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactUsScreenPreview() {
    ContactUsScreen()
}


package com.vishingshield.ai.ui.screens.settings.numbers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishingshield.ai.ui.theme.NavyBackground
import com.vishingshield.ai.ui.theme.Turquoise
import com.vishingshield.ai.ui.theme.White

private val CardColor = Color(0xFF24365F)
private val MutedText = Color(0xFFA9B9D0)
private val Orange = Color(0xFFFFB66D)

private data class PhoneNumber(
    val id: Int,
    val number: String,
    val isVerified: Boolean = false
)

@Composable
fun MyNumbersScreen(
    onBackClick: () -> Unit = {},
    onAddNumberClick: () -> Unit = {},
    onVerifyClick: () -> Unit = {}
) {
    val numbers = remember {
        mutableStateListOf(
            PhoneNumber(1, "+20 107 846 2437", true),
            PhoneNumber(2, "+20 128 856 3548", false)
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var showVerifyDialog by remember { mutableStateOf(false) }
    var editingNumber by remember { mutableStateOf<PhoneNumber?>(null) }
    var nextId by remember { mutableIntStateOf(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    color = White,
                    fontSize = 30.sp,
                    modifier = Modifier.clickable {
                        onBackClick()
                    }
                )

                Spacer(modifier = Modifier.width(18.dp))

                Column {
                    Text(
                        text = "My Numbers",
                        color = White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${numbers.size} numbers",
                        color = MutedText,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Add your phone numbers so Vishing Shield can protect them from suspicious calls.",
                color = MutedText,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            numbers.forEach { phone ->
                NumberCard(
                    phoneNumber = phone.number,
                    isVerified = phone.isVerified,
                    onVerifyClick = {
                        showVerifyDialog = true
                    },
                    onEditClick = {
                        editingNumber = phone
                    },
                    onDeleteClick = {
                        numbers.remove(phone)
                    }
                )

                Spacer(modifier = Modifier.height(15.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    showAddDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Turquoise,
                    contentColor = NavyBackground
                )
            ) {
                Text(
                    text = "+  Add Number",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Add Number Dialog
    if (showAddDialog) {
        NumberInputDialog(
            title = "Add Number",
            initialNumber = "",
            confirmText = "Add",
            onDismiss = {
                showAddDialog = false
            },
            onConfirm = { newNumber ->
                numbers.add(
                    PhoneNumber(
                        id = nextId++,
                        number = newNumber
                    )
                )
                showAddDialog = false
            }
        )
    }

    // Edit Number Dialog
    editingNumber?.let { phone ->
        NumberInputDialog(
            title = "Edit Number",
            initialNumber = phone.number,
            confirmText = "Save",
            onDismiss = {
                editingNumber = null
            },
            onConfirm = { updatedNumber ->
                val index = numbers.indexOfFirst {
                    it.id == phone.id
                }

                if (index != -1) {
                    numbers[index] = phone.copy(
                        number = updatedNumber
                    )
                }

                editingNumber = null
            }
        )
    }

    // Verify Information Dialog
    if (showVerifyDialog) {
        AlertDialog(
            onDismissRequest = {
                showVerifyDialog = false
            },
            containerColor = CardColor,
            title = {
                Text(
                    text = "Verify Number",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Phone number verification will be available when the OTP service is connected.",
                    color = MutedText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showVerifyDialog = false
                    }
                ) {
                    Text(
                        "OK",
                        color = Turquoise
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
    onConfirm: (String) -> Unit
) {
    var number by remember(initialNumber) {
        mutableStateOf(initialNumber)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        title = {
            Text(
                text = title,
                color = White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = number,
                onValueChange = {
                    number = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Phone Number")
                },
                placeholder = {
                    Text("+20 1XX XXX XXXX")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = Turquoise,
                    unfocusedBorderColor = MutedText,
                    focusedLabelColor = Turquoise,
                    unfocusedLabelColor = MutedText,
                    cursorColor = Turquoise
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanNumber = number.trim()

                    if (cleanNumber.isNotBlank()) {
                        onConfirm(cleanNumber)
                    }
                },
                enabled = number.isNotBlank()
            ) {
                Text(
                    confirmText,
                    color = Turquoise
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(
                    "Cancel",
                    color = MutedText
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
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 90.dp)
                .padding(
                    horizontal = 16.dp,
                    vertical = 17.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = if (isVerified) {
                            Turquoise.copy(alpha = 0.15f)
                        } else {
                            Orange.copy(alpha = 0.15f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVerified) {
                        Icons.Outlined.VerifiedUser
                    } else {
                        Icons.Outlined.Security
                    },
                    contentDescription = if (isVerified) {
                        "Verified"
                    } else {
                        "Not verified"
                    },
                    tint = if (isVerified) Turquoise else Orange,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Number and Status
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = phoneNumber,
                    color = White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(7.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isVerified) {
                        Turquoise.copy(alpha = 0.15f)
                    } else {
                        Orange.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = if (isVerified) {
                            "Verified"
                        } else {
                            "Not verified"
                        },
                        color = if (isVerified) Turquoise else Orange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            // Verify Button
            if (!isVerified) {
                OutlinedButton(
                    onClick = onVerifyClick,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(
                        horizontal = 14.dp,
                        vertical = 8.dp
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Turquoise
                    )
                ) {
                    Text(
                        text = "Verify",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // More Options Menu
            Box {
                IconButton(
                    onClick = {
                        menuExpanded = true
                    }
                ) {
                    Text(
                        text = "⋮",
                        color = MutedText,
                        fontSize = 26.sp
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    },
                    modifier = Modifier.background(CardColor)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Edit",
                                color = White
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
                                "Delete",
                                color = Color(0xFFFF7777)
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

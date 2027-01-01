
package com.vishingshield.ai.ui.screens.settings.legal

import com.vishingshield.ai.ui.theme.themed
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.vishingshield.ai.R

private val TermsBackground: Color
    @Composable get() = themed(Color(0xFF141F3B)) { background }
private val TermsCard: Color
    @Composable get() = themed(Color(0xFF24365F)) { surface }
private val TermsTurquoise: Color
    @Composable get() = themed(Color(0xFF4EE1C2)) { primary }
private val TermsWhite: Color
    @Composable get() = themed(Color(0xFFFFFFFF)) { textPrimary }
private val TermsMuted: Color
    @Composable get() = themed(Color(0xFFA9B9D0)) { textSecondary }
private val TermsDivider: Color
    @Composable get() = themed(Color(0xFF35476A)) { inputBackground }

private data class TermItem(
    val number: String,
    val titleRes: Int,
    val descriptionRes: Int,
    val badgeColor: Color
)

private val termsItems = listOf(
    TermItem(
        number = "1",
        titleRes = R.string.terms_screen_section_1_title,
        descriptionRes = R.string.terms_screen_section_1_description,
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "2",
        titleRes = R.string.terms_screen_section_2_title,
        descriptionRes = R.string.terms_screen_section_2_description,
        badgeColor = Color(0xFF51465C)
    ),
    TermItem(
        number = "3",
        titleRes = R.string.terms_screen_section_3_title,
        descriptionRes = R.string.terms_screen_section_3_description,
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "4",
        titleRes = R.string.terms_screen_section_4_title,
        descriptionRes = R.string.terms_screen_section_4_description,
        badgeColor = Color(0xFF28576A)
    ),
    TermItem(
        number = "5",
        titleRes = R.string.terms_screen_section_5_title,
        descriptionRes = R.string.terms_screen_section_5_description,
        badgeColor = Color(0xFF28576A)
    )
)

@Composable
fun TermsOfUseScreen(
    onBackClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TermsBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 28.dp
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
                        contentDescription = stringResource(
                            R.string.terms_screen_back
                        ),
                        tint = TermsWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = stringResource(
                            R.string.terms_screen_title
                        ),
                        color = TermsWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(
                            R.string.terms_screen_subtitle
                        ),
                        color = TermsMuted,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Introduction Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(19.dp),
                colors = CardDefaults.cardColors(
                    containerColor = TermsCard
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    themed(Color(0xFF20545D)) { protectedCard },
                                    themed(Color(0xFF24365F)) { surface }
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.terms_screen_intro_title
                                ),
                                color = TermsWhite,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            Text(
                                text = stringResource(
                                    R.string.terms_screen_intro_description
                                ),
                                color = TermsMuted,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    TermsTurquoise.copy(alpha = 0.16f),
                                    RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = stringResource(
                                    R.string.terms_screen_document_description
                                ),
                                tint = TermsTurquoise,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Terms Sections Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = TermsCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 7.dp
                    )
                ) {
                    termsItems.forEachIndexed { index, item ->

                        TermRow(item = item)

                        if (index != termsItems.lastIndex) {
                            HorizontalDivider(
                                color = TermsDivider,
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Effective Date
            Text(
                text = stringResource(
                    R.string.terms_screen_effective_date
                ),
                color = TermsMuted,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TermRow(
    item: TermItem
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 17.dp),
        verticalAlignment = Alignment.Top
    ) {

        // Number Badge
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    color = themed(item.badgeColor) {
                    if (item.badgeColor == Color(0xFF51465C)) inputBackground else protectedCard
                },
                    shape = RoundedCornerShape(9.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.number,
                color = TermsTurquoise,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(13.dp))

        // Title and Description
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(item.titleRes),
                color = TermsWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = stringResource(item.descriptionRes),
                color = TermsMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TermsOfUseScreenPreview() {
    TermsOfUseScreen()
}

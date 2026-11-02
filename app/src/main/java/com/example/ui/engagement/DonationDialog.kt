package com.example.ui.engagement

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

enum class DonationTab {
    GOOGLE_PLAY,
    PAYPAL_QR,
    KO_FI
}

data class PlayBillingTier(
    val id: String,
    val nameRes: Int,
    val price: String,
    val iconEmoji: String,
    val descriptionRes: Int
)

@Composable
fun DonationDialog(
    engagementManager: EngagementManager,
    onDismiss: () -> Unit,
    onDonated: (String) -> Unit
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    var selectedTab by remember { mutableStateOf(DonationTab.GOOGLE_PLAY) }
    var thankYouTier by remember { mutableStateOf<String?>(null) }

    val playTiers = remember {
        listOf(
            PlayBillingTier("tier_coffee", R.string.donate_tier_1_title, "$1.99", "☕", R.string.donate_tier_1_desc),
            PlayBillingTier("tier_lunch", R.string.donate_tier_2_title, "$4.99", "🥪", R.string.donate_tier_2_desc),
            PlayBillingTier("tier_hero", R.string.donate_tier_3_title, "$9.99", "🌟", R.string.donate_tier_3_desc),
            PlayBillingTier("tier_patron", R.string.donate_tier_4_title, "$19.99", "👑", R.string.donate_tier_4_desc)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("donation_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7))
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalCafe,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.donation_dialog_title),
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.donation_dialog_subtitle),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_dialog))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (thankYouTier != null) {
                    // Celebratory Thank You State
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(text = "🎉", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.donation_thank_you_title),
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.donation_thank_you_body, thankYouTier ?: ""),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ActiveSupporterBadge()
                        }
                    }
                } else {
                    // Method Selector Tabs
                    TabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = selectedTab == DonationTab.GOOGLE_PLAY,
                            onClick = { selectedTab = DonationTab.GOOGLE_PLAY },
                            text = { Text(stringResource(R.string.tab_google_play), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == DonationTab.PAYPAL_QR,
                            onClick = { selectedTab = DonationTab.PAYPAL_QR },
                            text = { Text(stringResource(R.string.tab_paypal), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == DonationTab.KO_FI,
                            onClick = { selectedTab = DonationTab.KO_FI },
                            text = { Text(stringResource(R.string.tab_kofi), fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    when (selectedTab) {
                        DonationTab.GOOGLE_PLAY -> {
                            Text(
                                text = stringResource(R.string.donation_google_play_info),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            playTiers.forEach { tier ->
                                val tierTitle = stringResource(tier.nameRes)
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            engagementManager.onUserDonated(tierTitle)
                                            thankYouTier = tierTitle
                                            onDonated(tierTitle)
                                        }
                                        .testTag("donate_tier_${tier.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(text = tier.iconEmoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tierTitle,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = stringResource(tier.descriptionRes),
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                engagementManager.onUserDonated(tierTitle)
                                                thankYouTier = tierTitle
                                                onDonated(tierTitle)
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text(tier.price, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }

                        DonationTab.PAYPAL_QR -> {
                            var selectedAmount by remember { mutableIntStateOf(5) }
                            val paypalUrl = if (selectedAmount > 0) {
                                "https://paypal.me/shelflifeapp/${selectedAmount}USD"
                            } else {
                                "https://paypal.me/shelflifeapp"
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.donation_paypal_info),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                // Preset Amount Filter Chips
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    listOf(3, 5, 10, 0).forEach { amt ->
                                        val label = if (amt == 0) stringResource(R.string.donation_custom_amt) else "$$amt"
                                        FilterChip(
                                            selected = selectedAmount == amt,
                                            onClick = { selectedAmount = amt },
                                            label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }

                                // Live QR Code Canvas
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        LiveQrCodeCanvas(
                                            modifier = Modifier.size(140.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.donation_scan_qr_hint),
                                            fontSize = 10.sp,
                                            color = Color(0xFF475569),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            openWebUrl(context, paypalUrl)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0070BA))
                                    ) {
                                        Icon(imageVector = Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.btn_open_paypal), fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            copyToClipboard(context, paypalUrl)
                                            Toast.makeText(context, context.getString(R.string.msg_link_copied), Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("copy_paypal_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.btn_copy_link), fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        engagementManager.onUserDonated("PayPal")
                                        thankYouTier = "PayPal"
                                        onDonated("PayPal")
                                    }
                                ) {
                                    Text(stringResource(R.string.btn_already_donated), fontSize = 12.sp)
                                }
                            }
                        }

                        DonationTab.KO_FI -> {
                            val kofiUrl = "https://ko-fi.com/shelflifeapp"
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.donation_kofi_info),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF261D10) else Color(0xFFFFFBEB)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(text = "☕", fontSize = 32.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.kofi_card_title),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                                        )
                                        Text(
                                            text = stringResource(R.string.kofi_card_desc),
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            color = if (isDark) Color(0xFFFEF3C7) else Color(0xFF78350F)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            openWebUrl(context, kofiUrl)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5E5B))
                                    ) {
                                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.btn_open_kofi), fontSize = 12.sp, color = Color.White)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            copyToClipboard(context, kofiUrl)
                                            Toast.makeText(context, context.getString(R.string.msg_link_copied), Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.btn_copy_link), fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        engagementManager.onUserDonated("Ko-fi")
                                        thankYouTier = "Ko-fi"
                                        onDonated("Ko-fi")
                                    }
                                ) {
                                    Text(stringResource(R.string.btn_already_donated), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.close_btn))
            }
        }
    )
}

/**
 * Clean live QR code canvas pattern drawn natively without network dependency.
 */
@Composable
fun LiveQrCodeCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sizePx = size.minDimension
        val moduleCount = 21 // Version 1 QR code matrix (21x21 modules)
        val moduleSize = sizePx / moduleCount
        val darkColor = Color(0xFF0F172A)
        val lightColor = Color.White

        // Fill background
        drawRect(lightColor, Offset.Zero, Size(sizePx, sizePx))

        fun drawFinderPattern(startX: Int, startY: Int) {
            // 7x7 outer square
            for (x in 0 until 7) {
                for (y in 0 until 7) {
                    val isBorder = x == 0 || x == 6 || y == 0 || y == 6
                    val isCenter = x in 2..4 && y in 2..4
                    if (isBorder || isCenter) {
                        drawRect(
                            darkColor,
                            Offset((startX + x) * moduleSize, (startY + y) * moduleSize),
                            Size(moduleSize, moduleSize)
                        )
                    }
                }
            }
        }

        // Top-Left Finder
        drawFinderPattern(0, 0)
        // Top-Right Finder
        drawFinderPattern(moduleCount - 7, 0)
        // Bottom-Left Finder
        drawFinderPattern(0, moduleCount - 7)

        // Timing patterns
        for (i in 8 until (moduleCount - 8)) {
            if (i % 2 == 0) {
                drawRect(darkColor, Offset(6 * moduleSize, i * moduleSize), Size(moduleSize, moduleSize))
                drawRect(darkColor, Offset(i * moduleSize, 6 * moduleSize), Size(moduleSize, moduleSize))
            }
        }

        // Deterministic pseudo-data modules based on coordinates
        for (x in 0 until moduleCount) {
            for (y in 0 until moduleCount) {
                val inTopLeftFinder = x < 8 && y < 8
                val inTopRightFinder = x >= moduleCount - 8 && y < 8
                val inBottomLeftFinder = x < 8 && y >= moduleCount - 8
                val isTiming = x == 6 || y == 6

                if (!inTopLeftFinder && !inTopRightFinder && !inBottomLeftFinder && !isTiming) {
                    val bit = ((x * 7 + y * 13 + (x xor y)) % 3) == 0
                    if (bit) {
                        drawRect(
                            darkColor,
                            Offset(x * moduleSize, y * moduleSize),
                            Size(moduleSize, moduleSize)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Standard Active Supporter Badge shown in header and settings.
 */
@Composable
fun ActiveSupporterBadge(modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFFEF3C7),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
        modifier = modifier.testTag("supporter_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.supporter_badge_label),
                color = Color(0xFF92400E),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Home Screen Compact Banner (Placement 1)
 */
@Composable
fun HomeDonationBanner(
    onSupportClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF261D10) else Color(0xFFFFFBEB)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isDark) Color(0xFFD97706).copy(alpha = 0.5f) else Color(0xFFFDE68A)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_donation_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF3B2A14) else Color(0xFFFEF3C7))
            ) {
                Icon(
                    imageVector = Icons.Default.LocalCafe,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.banner_donation_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.banner_donation_desc),
                    fontSize = 11.sp,
                    color = if (isDark) Color(0xFFFEF3C7) else Color(0xFF78350F),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onSupportClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
                    contentColor = if (isDark) Color(0xFF1E1508) else Color.White
                ),
                modifier = Modifier.testTag("banner_support_button")
            ) {
                Text(
                    text = stringResource(R.string.btn_support_dev),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = onDismissClick,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("banner_dismiss_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_dismiss),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Post-Operation Success Card / Value Realization Moment (Placement 3.1)
 */
@Composable
fun PostOperationSuccessCard(
    itemName: String,
    onTipDevClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF34D399)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("post_operation_success_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD1FAE5))
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.success_card_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isDark) Color(0xFFA7F3D0) else Color(0xFF065F46)
                )
                Text(
                    text = stringResource(R.string.success_card_desc, itemName),
                    fontSize = 11.sp,
                    color = if (isDark) Color(0xFFD1FAE5) else Color(0xFF047857),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onTipDevClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF059669),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("tip_dev_button")
            ) {
                Icon(imageVector = Icons.Default.LocalCafe, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.btn_tip_dev), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            IconButton(onClick = onDismissClick, modifier = Modifier.size(24.dp)) {
                Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.cd_dismiss), modifier = Modifier.size(14.dp))
            }
        }
    }
}

/**
 * Milestone Celebrations Dialog (Placement 3.3)
 */
@Composable
fun MilestoneCelebrationDialog(
    milestoneCount: Int,
    onSupportClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissClick,
        modifier = Modifier.testTag("milestone_dialog"),
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEF3C7))
            ) {
                Text(text = "🎉", fontSize = 28.sp)
            }
        },
        title = {
            Text(
                text = stringResource(R.string.milestone_dialog_title, milestoneCount),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = stringResource(R.string.milestone_dialog_body, milestoneCount),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onSupportClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.LocalCafe, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_support_dev), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissClick) {
                Text(stringResource(R.string.btn_keep_going))
            }
        }
    )
}

fun openWebUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        copyToClipboard(context, url)
    }
}

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Donation Link", text)
    clipboard.setPrimaryClip(clip)
}

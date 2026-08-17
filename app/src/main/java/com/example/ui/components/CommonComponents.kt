package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import com.example.ui.theme.AlertDueRedGlass
import com.example.ui.theme.AlertDueRed
import com.example.ui.theme.AlertDueRedBg
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DeepSageGreen
import com.example.ui.theme.ForestGreenHeader
import com.example.ui.theme.GlassBgBottom
import com.example.ui.theme.GlassBgTop
import com.example.ui.theme.GlassBorderSage
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassBorderWhite
import com.example.ui.theme.GlassNavBg
import com.example.ui.theme.GlassPanelLight
import com.example.ui.theme.GlassPanelSage
import com.example.ui.theme.GlassShadowTint
import com.example.ui.theme.SageAccent
import com.example.ui.theme.SageCardBg
import com.example.ui.theme.SageOutline
import com.example.ui.theme.SoftSageGreen
import com.example.ui.theme.SuccessPaidGreen
import com.example.ui.theme.SuccessPaidGreenBg
import com.example.ui.theme.SuccessPaidGreenGlass
import com.example.ui.theme.TextMutedDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.util.Localization
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.PartnerEntity
import com.example.ui.viewmodel.BottomTab
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen background modifier applying a soft cream background canvas.
 */
fun Modifier.glassScreenBackground(): Modifier = this.background(SoftCreamBackground)

/**
 * Clean flat / soft-UI card surface (White #FFFFFF with a subtle soft shadow, no heavy borders).
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    containerColor: Color = WhiteCardSurface,
    borderColor: Color = SoftCardBorder.copy(alpha = 0.6f),
    elevation: androidx.compose.ui.unit.Dp = 2.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val tagModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier

    Surface(
        shape = shape,
        color = containerColor,
        border = if (borderColor != Color.Transparent) androidx.compose.foundation.BorderStroke(1.dp, borderColor) else null,
        shadowElevation = elevation,
        modifier = modifier
            .then(tagModifier)
            .then(clickModifier)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

enum class DatePreset(val label: String) {
    ALL_TIME("Up to Date"),
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    CUSTOM("Custom Range")
}

fun isDateInPreset(
    timestamp: Long,
    preset: DatePreset,
    customStartMillis: Long = 0L,
    customEndMillis: Long = Long.MAX_VALUE
): Boolean {
    if (preset == DatePreset.ALL_TIME) return true
    val cal = java.util.Calendar.getInstance()
    return when (preset) {
        DatePreset.TODAY -> {
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val startToday = cal.timeInMillis
            timestamp >= startToday
        }
        DatePreset.YESTERDAY -> {
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val startToday = cal.timeInMillis
            val startYesterday = startToday - 86400000L
            timestamp in startYesterday until startToday
        }
        DatePreset.THIS_WEEK -> {
            cal.set(java.util.Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            timestamp >= cal.timeInMillis
        }
        DatePreset.THIS_MONTH -> {
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            timestamp >= cal.timeInMillis
        }
        DatePreset.CUSTOM -> {
            val endInclusive = if (customEndMillis < Long.MAX_VALUE) customEndMillis + 86399999L else Long.MAX_VALUE
            timestamp in customStartMillis..endInclusive
        }
        DatePreset.ALL_TIME -> true
    }
}

@Composable
fun PartnerAvatarImage(
    photoUri: String?,
    name: String,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    avatarColorHex: String = "#1E4D2B",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                try {
                    Color(android.graphics.Color.parseColor(avatarColorHex))
                } catch (e: Exception) {
                    DeepSageGreen
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val initial = name.trim().take(1).uppercase(Locale.getDefault())
            Text(
                text = if (initial.isNotBlank()) initial else "A",
                color = Color.White,
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PdfExportDialog(
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit,
    reportTitle: String = "Report PDF"
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = AlertDueRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Export Statement",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ForestGreenHeader
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = reportTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepSageGreen
                )
                Text(
                    text = "Choose whether to share this PDF report directly via WhatsApp / apps or save it to your device's Downloads folder.",
                    fontSize = 12.sp,
                    color = TextSecondaryDark,
                    lineHeight = 17.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDownload()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepSageGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download PDF")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    onShare()
                    onDismiss()
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = DeepSageGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share PDF", color = ForestGreenHeader)
            }
        }
    )
}

fun formatInr(amount: Double, currency: String = "₹"): String {
    return currency + String.format(Locale.US, "%,.0f", amount)
}

fun formatInrWithDecimals(amount: Double, currency: String = "₹"): String {
    return currency + String.format(Locale.US, "%,.2f", amount)
}

fun formatDate(timeMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

fun formatDateTime(timeMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

/**
 * Formats a phone number in full international format for WhatsApp deep links:
 * - Strips all non-digit characters (spaces, +, -, parentheses, etc.)
 * - Strips leading zeros
 * - If 10 digits (e.g., 9876543210), prefixes with country code (default 91 for India) -> 919876543210
 * - If 12 digits starting with 91 (e.g., 919876543210), retains 919876543210
 * - Returns clean international digits string (no +, no spaces, no symbols) or null if invalid/blank.
 */
fun formatWhatsAppPhoneNumber(phoneNumber: String?, defaultCountryCode: String = "91"): String? {
    if (phoneNumber.isNullOrBlank()) return null
    val trimmed = phoneNumber.trim()
    val hasCountryCodePrefix = trimmed.startsWith("+")
    
    // Strip non-digit characters
    val digitsOnly = trimmed.filter { it.isDigit() }
    if (digitsOnly.isEmpty()) return null

    // Strip leading zeros
    val strippedZeros = digitsOnly.trimStart('0')
    if (strippedZeros.isEmpty()) return null

    return when {
        // If explicitly prefixed with '+', we assume the user specified the full international country code
        hasCountryCodePrefix -> strippedZeros
        // Standard 10-digit Indian mobile number -> prefix with country code (91)
        strippedZeros.length == 10 -> "$defaultCountryCode$strippedZeros"
        // 12 digits already starting with defaultCountryCode (e.g. 91...)
        strippedZeros.length == 12 && strippedZeros.startsWith(defaultCountryCode) -> strippedZeros
        // Other valid international length (10 to 15 digits)
        strippedZeros.length in 10..15 -> strippedZeros
        // Shorter than 10 digits (e.g. 7-9 digits from local input)
        strippedZeros.length in 7..9 -> "$defaultCountryCode$strippedZeros"
        else -> null
    }
}

/**
 * Standardizes a phone number for local Room database storage (digits only, 10-digit standard where applicable).
 */
fun cleanPhoneNumber(phoneNumber: String?): String {
    if (phoneNumber.isNullOrBlank()) return ""
    val digits = phoneNumber.filter { it.isDigit() }.trimStart('0')
    return when {
        digits.length == 10 -> digits
        digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
        digits.length > 10 -> digits.takeLast(10)
        else -> digits
    }
}

/**
 * Validates whether the given phone string represents a valid 10-digit mobile number.
 */
fun isValid10DigitPhoneNumber(phoneNumber: String?): Boolean {
    if (phoneNumber.isNullOrBlank()) return false
    val digits = phoneNumber.filter { it.isDigit() }.trimStart('0')
    return digits.length == 10 || (digits.length == 12 && digits.startsWith("91"))
}

fun openDialer(context: Context, phoneNumber: String) {
    val clean = phoneNumber.filter { it.isDigit() || it == '+' }
    if (clean.isBlank()) {
        Toast.makeText(context, "No phone number available to call.", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open dialer: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Opens WhatsApp using the standard deep link: https://wa.me/<countrycode><number> (no +, no spaces, no symbols).
 * If the customer has no phone number or format is invalid, shows a prompt to the user or falls back to a fallback handler.
 */
fun openWhatsApp(
    context: Context,
    phoneNumber: String?,
    message: String = "",
    onNoPhoneFallback: (() -> Unit)? = null
): Boolean {
    val formattedNumber = formatWhatsAppPhoneNumber(phoneNumber)
    if (formattedNumber.isNullOrBlank()) {
        if (onNoPhoneFallback != null) {
            onNoPhoneFallback()
        } else {
            Toast.makeText(
                context,
                "Please add a valid phone number for this customer first to share on WhatsApp.",
                Toast.LENGTH_LONG
            ).show()
        }
        return false
    }

    try {
        val url = if (message.isNotBlank()) {
            "https://wa.me/$formattedNumber?text=${Uri.encode(message)}"
        } else {
            "https://wa.me/$formattedNumber"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open WhatsApp: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        return false
    }
}

@Composable
fun AppTopHeader(
    title: String = "AIDHUNT Trac",
    showBack: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    settings: AppSettingsEntity,
    partners: List<PartnerEntity>,
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    onPartnerSelected: (PartnerEntity) -> Unit
) {
    var showPartnerDropdown by remember { mutableStateOf(false) }
    val isTamil = settings.language == "TA"

    Surface(
        color = DeepSageGreen.copy(alpha = 0.95f),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Back button or App Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (showBack && onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("top_app_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isTamil) "பின்செல்" else "Back",
                                tint = Color.White
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Agriculture,
                                contentDescription = "Tractor Icon",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Right: Sync status & Profile avatar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sync Status Button
                    val infiniteTransition = rememberInfiniteTransition(label = "sync_spin")
                    val rotation by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "rotation"
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSyncing) SoftSageGreen else Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .clickable(onClick = onSyncClick)
                            .testTag("sync_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isSyncing) Icons.Default.Sync else Icons.Default.CloudDone,
                                contentDescription = "Sync",
                                tint = if (isSyncing) DeepSageGreen else Color.White,
                                modifier = Modifier
                                    .size(14.dp)
                                    .let { m -> if (isSyncing) m.rotate(rotation) else m }
                            )
                            Text(
                                text = if (isSyncing) {
                                    if (isTamil) "ஒத்திசைக்கிறது" else "Syncing"
                                } else {
                                    if (isTamil) "ஒத்திசைக்கப்பட்டது" else "Synced"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSyncing) DeepSageGreen else Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Profile Avatar Circle
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { showPartnerDropdown = true }
                                .testTag("partner_selector_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.activePartnerName.take(1).uppercase(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showPartnerDropdown,
                            onDismissRequest = { showPartnerDropdown = false }
                        ) {
                            Text(
                                text = if (isTamil) "பங்குதாரரை மாற்றவும்" else "Switch Active Partner",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSageGreen,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            partners.forEach { partner ->
                                val isActive = settings.activePartnerName.contains(partner.name)
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "${partner.name} (${partner.role})",
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isActive) DeepSageGreen else Color.Black
                                            )
                                            if (isActive) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = DeepSageGreen,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        onPartnerSelected(partner)
                                        showPartnerDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PieChartSlice(
    val name: String,
    val value: Double,
    val color: Color,
    val subText: String = ""
)

val ChartPalette = listOf(
    Color(0xFF2C5E43), // Deep Sage / Forest
    Color(0xFFD4A373), // Warm Sand / Gold
    Color(0xFF709775), // Soft Sage
    Color(0xFF415A77), // Slate Blue
    Color(0xFFE07A5F), // Terracotta
    Color(0xFF81B29A)  // Light Sage
)

@Composable
fun PartnerWithdrawalPieChart(
    slices: List<PieChartSlice>,
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SageOutline.copy(alpha = 0.6f))),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Partner Withdrawal Distribution",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenHeader
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (totalAmount <= 0 || slices.all { it.value <= 0 }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No withdrawal records matching current filter",
                        fontSize = 12.sp,
                        color = TextMutedDark,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Donut Canvas
                    Box(
                        modifier = Modifier
                            .size(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(118.dp)) {
                            val strokeWidth = 24.dp.toPx()
                            val radius = (size.minDimension - strokeWidth) / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            var startAngle = -90f
                            slices.filter { it.value > 0 }.forEach { slice ->
                                val sweepAngle = (slice.value / totalAmount).toFloat() * 360f
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(radius * 2, radius * 2),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                startAngle += sweepAngle
                            }
                        }

                        // Center total
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Total",
                                fontSize = 10.sp,
                                color = TextMutedDark
                            )
                            Text(
                                text = formatInr(totalAmount),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreenHeader
                            )
                        }
                    }

                    // Legend list
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        slices.forEach { slice ->
                            val percentage = if (totalAmount > 0) (slice.value / totalAmount * 100) else 0.0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(slice.color)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = slice.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ForestGreenHeader,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = String.format(Locale.US, "%.1f%%", percentage),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = slice.color
                                        )
                                    }
                                    Text(
                                        text = formatInr(slice.value) + if (slice.subText.isNotBlank()) " • ${slice.subText}" else "",
                                        fontSize = 11.sp,
                                        color = TextSecondaryDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CollapsibleFilterCard(
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    activeFiltersCount: Int,
    onClearFilters: () -> Unit,
    onApplyFilters: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isExpanded) SageCardBg else Color.White),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SageOutline.copy(alpha = 0.8f))),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filters",
                        tint = DeepSageGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Filter Records",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ForestGreenHeader
                    )
                    if (activeFiltersCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftSageGreen
                        ) {
                            Text(
                                text = "$activeFiltersCount active",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSageGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeFiltersCount > 0 && onApplyFilters == null) {
                        TextButton(
                            onClick = onClearFilters,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Reset", fontSize = 11.sp, color = AlertDueRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = DeepSageGreen
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()

                    if (onApplyFilters != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onClearFilters,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Reset All", fontSize = 12.sp, color = TextSecondaryDark)
                            }

                            Button(
                                onClick = onApplyFilters,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("btn_apply_filters"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepSageGreen)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Apply Filters", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    amount: Double,
    subtitle: String? = null,
    icon: ImageVector,
    containerColor: Color = GlassPanelSage,
    contentColor: Color = DeepSageGreen,
    modifier: Modifier = Modifier,
    isNegative: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.85f)
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(contentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formatInr(amount),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNegative && amount > 0) AlertDueRed else contentColor
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(isPaid: Boolean, pendingAmount: Double = 0.0, isTamil: Boolean = false, currency: String = "₹") {
    val bg = if (isPaid) SuccessPaidGreenBg else AlertDueRedBg
    val textCol = if (isPaid) SuccessPaidGreen else AlertDueRed
    val label = if (isPaid) {
        if (isTamil) "செலுத்தப்பட்டது" else "PAID"
    } else {
        if (isTamil) "நிலுவை: ${formatInr(pendingAmount, currency)}" else "DUE: ${formatInr(pendingAmount, currency)}"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(0.5.dp, textCol.copy(alpha = 0.25f)),
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textCol,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    labelColor: Color = TextMutedDark,
    valueColor: Color = ForestGreenHeader,
    isBoldValue: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = labelColor
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = if (isBoldValue) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor
        )
    }
}

@Composable
fun AppBottomNav(
    currentTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    isTamil: Boolean = false
) {
    Surface(
        color = GlassNavBg,
        shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            val colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DeepSageGreen,
                selectedTextColor = DeepSageGreen,
                indicatorColor = SoftSageGreen.copy(alpha = 0.8f),
                unselectedIconColor = TextMutedDark,
                unselectedTextColor = TextMutedDark
            )

            NavigationBarItem(
                selected = currentTab == BottomTab.HOME,
                onClick = { onTabSelected(BottomTab.HOME) },
                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                label = { Text(if (isTamil) "முகப்பு" else "Home", fontSize = 12.sp, fontWeight = if (currentTab == BottomTab.HOME) FontWeight.Bold else FontWeight.Normal) },
                colors = colors,
                modifier = Modifier.testTag("nav_home")
            )

            NavigationBarItem(
                selected = currentTab == BottomTab.REPORT,
                onClick = { onTabSelected(BottomTab.REPORT) },
                icon = { Icon(Icons.Default.Assessment, contentDescription = "Report") },
                label = { Text(if (isTamil) "அறிக்கைகள்" else "Report", fontSize = 12.sp, fontWeight = if (currentTab == BottomTab.REPORT) FontWeight.Bold else FontWeight.Normal) },
                colors = colors,
                modifier = Modifier.testTag("nav_report")
            )

            NavigationBarItem(
                selected = currentTab == BottomTab.NEW_ENTRY,
                onClick = { onTabSelected(BottomTab.NEW_ENTRY) },
                icon = { Icon(Icons.Default.Add, contentDescription = "New Entry") },
                label = { Text(if (isTamil) "புதிய பதிவு" else "New Entry", fontSize = 12.sp, fontWeight = if (currentTab == BottomTab.NEW_ENTRY) FontWeight.Bold else FontWeight.Normal) },
                colors = colors,
                modifier = Modifier.testTag("nav_new_entry")
            )

            NavigationBarItem(
                selected = currentTab == BottomTab.ACCOUNT,
                onClick = { onTabSelected(BottomTab.ACCOUNT) },
                icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                label = { Text(if (isTamil) "கணக்கு" else "Account", fontSize = 12.sp, fontWeight = if (currentTab == BottomTab.ACCOUNT) FontWeight.Bold else FontWeight.Normal) },
                colors = colors,
                modifier = Modifier.testTag("nav_account")
            )
        }
    }
}

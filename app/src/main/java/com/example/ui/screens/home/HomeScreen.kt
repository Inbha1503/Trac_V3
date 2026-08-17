package com.example.ui.screens.home

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.PartnerEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.PartnerAvatarImage
import com.example.ui.components.formatDate
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatInr
import com.example.ui.components.openDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.text.SimpleDateFormat
import java.util.*

fun getWorkTypeIcon(workType: String): ImageVector {
    return when {
        workType.contains("Ploughing", ignoreCase = true) -> Icons.Default.Build
        workType.contains("Rotavator", ignoreCase = true) -> Icons.Default.Agriculture
        workType.contains("Harvester", ignoreCase = true) -> Icons.Default.Speed
        else -> Icons.Default.Agriculture
    }
}

fun getWorkTypeIconColor(workType: String): Color {
    return when {
        workType.contains("Ploughing", ignoreCase = true) -> Color(0xFF7B1FA2) // Purple
        workType.contains("Rotavator", ignoreCase = true) -> Color(0xFF2E7D32) // Green
        workType.contains("Harvester", ignoreCase = true) -> Color(0xFFE65100) // Orange
        else -> Color(0xFF1E4D2B) // Dark Green
    }
}

fun getWorkTypeIconBgColor(workType: String): Color {
    return when {
        workType.contains("Ploughing", ignoreCase = true) -> Color(0xFFF3E5F5)
        workType.contains("Rotavator", ignoreCase = true) -> Color(0xFFE8F5E9)
        workType.contains("Harvester", ignoreCase = true) -> Color(0xFFFFE0B2)
        else -> Color(0xFFE2EFE0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: AppSettingsEntity,
    totalReceived: Double,
    totalPending: Double,
    availableBalance: Double,
    recentJobs: List<JobEntryEntity>,
    partners: List<PartnerEntity>,
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    onPartnerSelected: (PartnerEntity) -> Unit,
    onFabClick: () -> Unit,
    onDeleteJob: (JobEntryEntity) -> Unit
) {
    val context = LocalContext.current
    val isTamil = settings.language == "TA"

    var selectedJobForDetails by remember { mutableStateOf<JobEntryEntity?>(null) }
    var jobToDelete by remember { mutableStateOf<JobEntryEntity?>(null) }
    var partnerDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick,
                containerColor = Color(0xFF1E4D2B),
                contentColor = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Entry", tint = Color.White)
                    Text(
                        text = if (isTamil) "புதிய பதிவு" else "New Entry",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- 1. Custom Dashboard Header ---
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth().shadow(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left Brand/Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2EFE0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("AIDHUNT Trac", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                            Text(settings.businessName, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    // Right User Switch & Sync
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onSyncClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (isSyncing) Icons.Default.Sync else Icons.Default.CloudQueue,
                                contentDescription = "Sync",
                                tint = if (isSyncing) Color(0xFF1E4D2B) else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Partner Switcher Circle Avatar
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFEEEEEE))
                                    .clickable { partnerDropdownExpanded = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1E4D2B)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = settings.activePartnerName.take(1).uppercase(),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = settings.activePartnerName.split(" ").firstOrNull() ?: "",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.DarkGray)
                            }

                            DropdownMenu(
                                expanded = partnerDropdownExpanded,
                                onDismissRequest = { partnerDropdownExpanded = false }
                            ) {
                                partners.forEach { partner ->
                                    DropdownMenuItem(
                                        text = { Text(partner.name, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            onPartnerSelected(partner)
                                            partnerDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // --- 2. Financial Metrics ---
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Received Card
                        Card(
                            modifier = Modifier.weight(1f).height(65.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1FDF5))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFC8E6C9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                }
                                Column {
                                    Text(if (isTamil) "மொத்த வரவு" else "Total Received", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                    Text(formatInr(totalReceived, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }

                        // Pending Card
                        Card(
                            modifier = Modifier.weight(1f).height(65.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFFFCDD2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PendingActions, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                                }
                                Column {
                                    Text(if (isTamil) "மொத்த நிலுவை" else "Total Due", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                    Text(formatInr(totalPending, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                }
                            }
                        }
                    }
                }

                // --- 3. Available cash in hand ---
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                Text(
                                    text = if (isTamil) "ரொக்க இருப்பு" else "Available Balance",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Text(
                                text = formatInr(availableBalance, settings.currency),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (availableBalance >= 0) Color(0xFF1E4D2B) else Color(0xFFC62828)
                            )
                        }
                    }
                }

                // --- 4. Recent Jobs Section Header ---
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTamil) "சமீபத்திய வேலைகள்" else "Recent Job Entries",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "${recentJobs.size} Entries",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // --- 5. Jobs list ---
                if (recentJobs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isTamil) "வேலை பதிவுகள் எதுவும் இல்லை" else "No job entries found", color = Color.Gray)
                        }
                    }
                } else {
                    items(recentJobs, key = { it.id }) { job ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedJobForDetails = job }
                                .padding(vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Custom Colorful icon
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(getWorkTypeIconBgColor(job.workType)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getWorkTypeIcon(job.workType),
                                            contentDescription = null,
                                            tint = getWorkTypeIconColor(job.workType),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = job.customerName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "${Localization.getWorkTypeLabel(job.workType, isTamil)} • ${job.tractorLabel.split(" ").firstOrNull() ?: job.tractorLabel}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = "${job.operatorName} (Operator)",
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatInr(job.totalAmount, settings.currency),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF1E4D2B)
                                        )
                                        if (job.pendingAmount > 0) {
                                            Text(
                                                text = "Due: ${formatInr(job.pendingAmount, settings.currency)}",
                                                fontSize = 10.sp,
                                                color = Color(0xFFC62828),
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Text(
                                                text = "Paid",
                                                fontSize = 10.sp,
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { selectedJobForDetails = job },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom spacer for floating action button
                item {
                    Spacer(modifier = Modifier.height(70.dp))
                }
            }
        }
    }

    // --- Job Details Dialog ---
    selectedJobForDetails?.let { job ->
        JobDetailsDialog(
            isTamil = isTamil,
            currency = settings.currency,
            job = job,
            businessName = settings.businessName,
            onDismiss = { selectedJobForDetails = null },
            onDelete = {
                jobToDelete = job
                selectedJobForDetails = null
            }
        )
    }

    // --- Delete confirmation dialog ---
    jobToDelete?.let { job ->
        AlertDialog(
            onDismissRequest = { jobToDelete = null },
            title = { Text(if (isTamil) "வேலையை நீக்கவா?" else "Delete Job Work?") },
            text = { Text(if (isTamil) "இந்த வேலைப் பதிவை நிரந்தரமாக நீக்க விரும்புகிறீர்களா?" else "Are you sure you want to delete this tractor job work log?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteJob(job)
                        jobToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text(if (isTamil) "நீக்கு" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { jobToDelete = null }) {
                    Text(if (isTamil) "ரத்து" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun JobDetailsDialog(
    isTamil: Boolean,
    currency: String,
    job: JobEntryEntity,
    businessName: String,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val displayFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    val dateStr = displayFormat.format(Date(job.startTimeMillis))

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF5F5F5)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = Color(0xFF1E4D2B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Job Details",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Dial Customer
                        IconButton(onClick = {
                            if (job.customerPhone.isNotBlank()) {
                                openDialer(context, job.customerPhone)
                            }
                        }) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Highlights Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(getWorkTypeIconBgColor(job.workType)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getWorkTypeIcon(job.workType),
                                        contentDescription = null,
                                        tint = getWorkTypeIconColor(job.workType),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = job.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = job.customerLocation.ifBlank { "Viralimalai Village" },
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatInr(job.totalAmount, currency),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF1E4D2B)
                                )
                                Text(
                                    text = if (job.pendingAmount > 0) "Due: ${formatInr(job.pendingAmount, currency)}" else "Fully Paid",
                                    fontSize = 12.sp,
                                    color = if (job.pendingAmount > 0) Color(0xFFC62828) else Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Metadata Grid
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                // Date & Time
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Date & Time", fontSize = 10.sp, color = Color.Gray)
                                        Text(dateStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Operator
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Operator", fontSize = 10.sp, color = Color.Gray)
                                        Text(job.operatorName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Divider(color = Color(0xFFEEEEEE))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                // Tractor
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Tractor (Chassis No.)", fontSize = 9.sp, color = Color.Gray)
                                        Text(job.tractorLabel.split(" ").firstOrNull() ?: job.tractorLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Work type
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Work Details", fontSize = 10.sp, color = Color.Gray)
                                        Text(Localization.getWorkTypeLabel(job.workType, isTamil), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    // Added by Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Added By Partner", fontSize = 9.sp, color = Color.Gray)
                                    Text(job.addedByPartner, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Hours Worked", fontSize = 9.sp, color = Color.Gray)
                                    Text(String.format(Locale.US, "%.1f hrs", job.durationMinutes / 60.0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Share on WhatsApp button & delete button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val workLabel = Localization.getWorkTypeLabel(job.workType, isTamil)
                                val msg = if (isTamil) {
                                    "வணக்கம் ${job.customerName},\nஉங்களின் வேலை விவரங்கள் (${workLabel}):\nநேரம்: ${job.durationMinutes / 60.0} மணிநேரம்\nமொத்த தொகை: ${formatInr(job.totalAmount)}\nபெற்ற தொகை: ${formatInr(job.amountReceived)}\nமீதமுள்ள நிலுவை: ${formatInr(job.pendingAmount)}\n\nநன்றி,\n${businessName}"
                                } else {
                                    "Namaste ${job.customerName},\nYour Tractor Work details (${job.workType}):\nDuration: ${job.durationMinutes / 60.0} hrs\nTotal Amount: ${formatInr(job.totalAmount)}\nPaid: ${formatInr(job.amountReceived)}\nBalance Due: ${formatInr(job.pendingAmount)}\n\nThank you,\n${businessName}"
                                }
                                openWhatsApp(context, job.customerPhone, msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share on WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

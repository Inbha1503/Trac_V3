package com.example.ui.screens.report

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.pdf.PdfGeneratorHelper
import com.example.ui.components.formatInr
import com.example.ui.components.openDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.screens.home.getWorkTypeIcon
import com.example.ui.screens.home.getWorkTypeIconBgColor
import com.example.ui.screens.home.getWorkTypeIconColor
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.text.SimpleDateFormat
import java.util.*

// Data class grouping jobs per customer for the details report
data class CustomerJobGroup(
    val customerName: String,
    val customerPhone: String,
    val customerLocation: String,
    val jobs: List<JobEntryEntity>,
    val totalAmount: Double,
    val totalReceived: Double,
    val totalPending: Double,
    val totalMinutes: Long,
    val primaryTractor: String,
    val primaryOperator: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsReportTab(
    settings: AppSettingsEntity,
    jobs: List<JobEntryEntity>,
    tractors: List<TractorEntity>,
    partners: List<PartnerEntity>,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    val context = LocalContext.current

    // Filters state
    var searchQuery by remember { mutableStateOf("") }
    var selectedOperatorFilter by remember { mutableStateOf("All") }
    var selectedTractorFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") } // All / Paid / Pending

    var operatorExpanded by remember { mutableStateOf(false) }
    var tractorExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    // Date range filter
    var datePresetSelection by remember { mutableStateOf("Today") }
    var dateDropdownExpanded by remember { mutableStateOf(false) }
    var startDate by remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        mutableStateOf(cal.time)
    }
    var endDate by remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
        mutableStateOf(cal.time)
    }

    val displayDateFormat = SimpleDateFormat("dd/MM/yy", Locale.US)
    val displayTimeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    val displayFullFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)

    fun applyDatePreset(preset: String) {
        val cal = Calendar.getInstance()
        when (preset) {
            "Today" -> {
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
                startDate = cal.time
                cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
                endDate = cal.time
            }
            "Yesterday" -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
                startDate = cal.time
                cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
                endDate = cal.time
            }
            "This Week" -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
                startDate = cal.time
                endDate = Calendar.getInstance().time
            }
            "This Month" -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
                startDate = cal.time
                endDate = Calendar.getInstance().time
            }
            "All Time" -> {
                cal.set(2025, 0, 1, 0, 0, 0)
                startDate = cal.time
                endDate = Calendar.getInstance().time
            }
        }
    }

    // Selected customer for full-screen detail view
    var selectedCustomerGroup by remember { mutableStateOf<CustomerJobGroup?>(null) }

    // Filter jobs
    val filteredJobs = remember(jobs, searchQuery, selectedOperatorFilter, selectedTractorFilter,
        selectedTypeFilter, selectedStatusFilter, startDate, endDate) {
        jobs.filter { job ->
            val matchesSearch = searchQuery.isBlank() ||
                    job.customerName.contains(searchQuery, ignoreCase = true) ||
                    job.customerLocation.contains(searchQuery, ignoreCase = true) ||
                    job.workType.contains(searchQuery, ignoreCase = true)
            val matchesOperator = selectedOperatorFilter == "All" || job.operatorName.equals(selectedOperatorFilter, ignoreCase = true)
            val matchesTractor = selectedTractorFilter == "All" || job.tractorLabel.contains(selectedTractorFilter, ignoreCase = true)
            val matchesType = selectedTypeFilter == "All" || job.workType.contains(selectedTypeFilter, ignoreCase = true)
            val matchesDate = job.startTimeMillis in startDate.time..endDate.time
            val matchesStatus = when (selectedStatusFilter) {
                "Paid" -> job.pendingAmount <= 0
                "Pending" -> job.pendingAmount > 0
                else -> true
            }
            matchesSearch && matchesOperator && matchesTractor && matchesType && matchesDate && matchesStatus
        }
    }

    // Group by customer
    val customerGroups = remember(filteredJobs) {
        filteredJobs.groupBy { it.customerName.trim() }.map { (name, jobList) ->
            val firstJob = jobList.first()
            CustomerJobGroup(
                customerName = name,
                customerPhone = firstJob.customerPhone,
                customerLocation = firstJob.customerLocation,
                jobs = jobList.sortedByDescending { it.startTimeMillis },
                totalAmount = jobList.sumOf { it.totalAmount },
                totalReceived = jobList.sumOf { it.amountReceived },
                totalPending = jobList.sumOf { it.pendingAmount },
                totalMinutes = jobList.sumOf { it.durationMinutes },
                primaryTractor = jobList.groupBy { it.tractorLabel }.maxByOrNull { it.value.size }?.key ?: firstJob.tractorLabel,
                primaryOperator = jobList.groupBy { it.operatorName }.maxByOrNull { it.value.size }?.key ?: firstJob.operatorName
            )
        }.sortedByDescending { it.totalAmount }
    }

    // Summary stats
    val totalBilled = filteredJobs.sumOf { it.totalAmount }
    val totalReceived = filteredJobs.sumOf { it.amountReceived }
    val totalPending = filteredJobs.sumOf { it.pendingAmount }
    val totalHoursAll = filteredJobs.sumOf { it.durationMinutes } / 60.0
    val jobCount = filteredJobs.size

    // Show full customer detail screen
    if (selectedCustomerGroup != null) {
        CustomerDetailScreen(
            group = selectedCustomerGroup!!,
            settings = settings,
            isTamil = isTamil,
            context = context,
            displayTimeFormat = displayTimeFormat,
            displayFullFormat = displayFullFormat,
            onBack = { selectedCustomerGroup = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        // --- Header Bar ---
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth().shadow(1.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                    Text(
                        text = if (isTamil) "விவர அறிக்கை" else "Details Report",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black
                    )
                }
                // PDF export
                IconButton(onClick = {
                    val file = PdfGeneratorHelper.generateDetailsReportPdf(
                        context = context,
                        settings = settings,
                        jobs = filteredJobs,
                        filterDescription = "Period: ${displayDateFormat.format(startDate)} - ${displayDateFormat.format(endDate)}"
                    )
                    file?.let { PdfGeneratorHelper.sharePdf(context, it, "Details Report - ${settings.businessName}") }
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = Color.Black)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // --- Date Presets + Range ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth().height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E4D2B))
                                .clickable { dateDropdownExpanded = true }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(datePresetSelection, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                        }
                        DropdownMenu(expanded = dateDropdownExpanded, onDismissRequest = { dateDropdownExpanded = false }) {
                            listOf("Today", "Yesterday", "This Week", "This Month", "All Time").forEach { p ->
                                DropdownMenuItem(text = { Text(p) }, onClick = {
                                    datePresetSelection = p; applyDatePreset(p); dateDropdownExpanded = false
                                })
                            }
                        }
                    }
                    // Start date
                    Row(
                        modifier = Modifier
                            .weight(1.4f).height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE))
                            .clickable {
                                val cal = Calendar.getInstance(); cal.time = startDate
                                DatePickerDialog(context, { _, y, m, d ->
                                    val c = Calendar.getInstance(); c.set(y, m, d, 0, 0, 0); startDate = c.time; datePresetSelection = "Custom"
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(displayDateFormat.format(startDate), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("12:00 AM", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                    Text("-", color = Color.Gray, fontWeight = FontWeight.Bold)
                    // End date
                    Row(
                        modifier = Modifier
                            .weight(1.4f).height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE))
                            .clickable {
                                val cal = Calendar.getInstance(); cal.time = endDate
                                DatePickerDialog(context, { _, y, m, d ->
                                    val c = Calendar.getInstance(); c.set(y, m, d, 23, 59, 59); endDate = c.time; datePresetSelection = "Custom"
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(displayDateFormat.format(endDate), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("11:59 PM", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                    // Calendar icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // --- Filter Row ---
            item {
                Text(
                    text = if (isTamil) "வடிகட்டிகள்" else "FILTERS",
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Operator
                    Box(modifier = Modifier.weight(1f)) {
                        FilterChipCard(
                            icon = Icons.Default.Person,
                            label = if (isTamil) "ஓட்டுநர்" else "Operator",
                            value = selectedOperatorFilter,
                            onClick = { operatorExpanded = true }
                        )
                        DropdownMenu(expanded = operatorExpanded, onDismissRequest = { operatorExpanded = false }) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedOperatorFilter = "All"; operatorExpanded = false })
                            partners.map { it.name }.distinct().forEach { op ->
                                DropdownMenuItem(text = { Text(op) }, onClick = { selectedOperatorFilter = op; operatorExpanded = false })
                            }
                        }
                    }
                    // Tractor
                    Box(modifier = Modifier.weight(1.3f)) {
                        FilterChipCard(
                            icon = Icons.Default.Agriculture,
                            label = if (isTamil) "டிராக்டர்" else "Tractor (Chassis No.)",
                            value = selectedTractorFilter,
                            onClick = { tractorExpanded = true }
                        )
                        DropdownMenu(expanded = tractorExpanded, onDismissRequest = { tractorExpanded = false }) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedTractorFilter = "All"; tractorExpanded = false })
                            tractors.map { it.chassisNo.ifBlank { it.label } }.distinct().forEach { tr ->
                                DropdownMenuItem(text = { Text(tr) }, onClick = { selectedTractorFilter = tr; tractorExpanded = false })
                            }
                        }
                    }
                    // Work / Extension
                    Box(modifier = Modifier.weight(1f)) {
                        FilterChipCard(
                            icon = Icons.Default.Build,
                            label = if (isTamil) "வேலை வகை" else "Work / Extension",
                            value = selectedTypeFilter,
                            onClick = { typeExpanded = true }
                        )
                        DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedTypeFilter = "All"; typeExpanded = false })
                            listOf("Rotavator", "5 Claws", "9 Claws", "Ploughing", "Loader", "Harvester").forEach { wt ->
                                DropdownMenuItem(text = { Text(wt) }, onClick = { selectedTypeFilter = wt; typeExpanded = false })
                            }
                        }
                    }
                }
            }

            // Status filter + Clear
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) {
                        FilterChipCard(
                            icon = Icons.Default.CheckCircle,
                            label = if (isTamil) "நிலை" else "Status",
                            value = selectedStatusFilter,
                            onClick = { statusExpanded = true }
                        )
                        DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                            listOf("All", "Paid", "Pending").forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { selectedStatusFilter = s; statusExpanded = false })
                            }
                        }
                    }
                    // Clear filters
                    OutlinedButton(
                        onClick = {
                            selectedOperatorFilter = "All"; selectedTractorFilter = "All"
                            selectedTypeFilter = "All"; selectedStatusFilter = "All"
                            searchQuery = ""
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isTamil) "அழி" else "Clear Filters", fontSize = 11.sp)
                    }
                }
            }

            // --- Today Summary Stats ---
            item {
                val dateLabel = when (datePresetSelection) {
                    "Today" -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(startDate)
                    "Yesterday" -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(startDate)
                    else -> "${displayDateFormat.format(startDate)} - ${displayDateFormat.format(endDate)}"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "சுருக்கம்" else "${datePresetSelection.uppercase()} SUMMARY",
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black
                    )
                    Text(dateLabel, fontSize = 10.sp, color = Color.Gray)
                }
            }

            item {
                // 2x3 summary grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.MonetizationOn,
                            iconBg = Color(0xFFE2EFE0), iconTint = Color(0xFF1E4D2B),
                            label = if (isTamil) "மொத்த வருவாய்" else "Total Revenue",
                            value = formatInr(totalBilled, settings.currency),
                            valueColor = Color(0xFF1E4D2B)
                        )
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.AccountBalanceWallet,
                            iconBg = Color(0xFFE3F2FD), iconTint = Color(0xFF1565C0),
                            label = if (isTamil) "பெற்றது" else "Received",
                            value = formatInr(totalReceived, settings.currency),
                            valueColor = Color(0xFF1565C0)
                        )
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Warning,
                            iconBg = Color(0xFFFFEBEE), iconTint = Color(0xFFC62828),
                            label = if (isTamil) "நிலுவை" else "Pending",
                            value = formatInr(totalPending, settings.currency),
                            valueColor = Color(0xFFC62828)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.LocalGasStation,
                            iconBg = Color(0xFFFFF3E0), iconTint = Color(0xFFE65100),
                            label = if (isTamil) "செலவுகள்" else "Total Expenses",
                            value = "—",
                            valueColor = Color(0xFFE65100)
                        )
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Agriculture,
                            iconBg = Color(0xFFF3E5F5), iconTint = Color(0xFF7B1FA2),
                            label = if (isTamil) "வேலைகள்" else "Job Done",
                            value = "$jobCount Jobs",
                            valueColor = Color(0xFF7B1FA2)
                        )
                        SummaryMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.AccessTime,
                            iconBg = Color(0xFFE0F7FA), iconTint = Color(0xFF006064),
                            label = if (isTamil) "மொத்த நேரம்" else "Total Hours",
                            value = String.format(Locale.US, "%.1f hrs", totalHoursAll),
                            valueColor = Color(0xFF006064)
                        )
                    }
                }
            }

            // --- Search ---
            item {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(if (isTamil) "வாடிக்கையாளர் தேடவும்..." else "Search customer...", fontSize = 13.sp, color = Color.Gray) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                            }
                        }
                    }
                }
            }

            // --- Customer list ---
            if (customerGroups.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                        Text(if (isTamil) "இந்த வரம்பில் வேலைகள் இல்லை" else "No jobs found in this range", color = Color.Gray)
                    }
                }
            } else {
                items(customerGroups, key = { it.customerName }) { group ->
                    val hasPending = group.totalPending > 0
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCustomerGroup = group }
                            .padding(vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = if (hasPending) Color(0xFFFFFBF8) else Color.White),
                        border = if (hasPending) CardDefaults.outlinedCardBorder() else CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape)
                                            .background(if (hasPending) Color(0xFFFFEBEE) else Color(0xFFE2EFE0)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            group.customerName.take(2).uppercase(),
                                            color = if (hasPending) Color(0xFFC62828) else Color(0xFF1E4D2B),
                                            fontWeight = FontWeight.Bold, fontSize = 13.sp
                                        )
                                    }
                                    Column {
                                        Text(group.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                        Text(group.customerPhone, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        formatInr(if (hasPending) group.totalPending else 0.0, settings.currency),
                                        fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                        color = if (hasPending) Color(0xFFC62828) else Color(0xFF2E7D32)
                                    )
                                    Surface(shape = RoundedCornerShape(4.dp), color = if (hasPending) Color(0xFFFFEBEE) else Color(0xFFE2EFE0)) {
                                        Text(
                                            if (hasPending) (if (isTamil) "நிலுவை" else "Due") else (if (isTamil) "கட்டினார்" else "Paid"),
                                            fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                            color = if (hasPending) Color(0xFFC62828) else Color(0xFF2E7D32),
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color(0xFFEEEEEE))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                JobInfoChip(icon = Icons.Default.AccessTime, label = formatDuration(group.totalMinutes))
                                JobInfoChip(icon = Icons.Default.MonetizationOn, label = formatInr(group.totalAmount, settings.currency))
                                JobInfoChip(icon = Icons.Default.Agriculture, label = group.primaryTractor.split(" ").firstOrNull() ?: group.primaryTractor)
                                JobInfoChip(icon = Icons.Default.Person, label = group.primaryOperator.split(" ").firstOrNull() ?: group.primaryOperator)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Full-screen Customer Details page (right panel from reference image)
@Composable
fun CustomerDetailScreen(
    group: CustomerJobGroup,
    settings: AppSettingsEntity,
    isTamil: Boolean,
    context: Context,
    displayTimeFormat: SimpleDateFormat,
    displayFullFormat: SimpleDateFormat,
    onBack: () -> Unit
) {
    val totalMinutesFormatted = formatDuration(group.totalMinutes)
    val primaryTractor = group.primaryTractor
    val primaryOperator = group.primaryOperator

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        // Header
        Surface(color = Color(0xFF1E4D2B), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        if (isTamil) "வாடிக்கையாளர் விவரங்கள்" else "Customer Details",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp
                    )
                }
                IconButton(onClick = {
                    val shareText = buildString {
                        append("*${settings.businessName}*\n")
                        append("Customer: ${group.customerName}\n")
                        append("Total: ${formatInr(group.totalAmount, settings.currency)}\n")
                        append("Paid: ${formatInr(group.totalReceived, settings.currency)}\n")
                        append("Due: ${formatInr(group.totalPending, settings.currency)}\n")
                        append("Jobs: ${group.jobs.size}")
                    }
                    openWhatsApp(context, group.customerPhone, shareText)
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Customer name card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE2EFE0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(group.customerName.take(2).uppercase(), color = Color(0xFF1E4D2B), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Column {
                                Text(group.customerName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                                Text(group.customerPhone, fontSize = 13.sp, color = Color.Gray)
                            }
                        }
                        IconButton(
                            onClick = { openDialer(context, group.customerPhone) },
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFE2EFE0))
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Call Customer action card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { openDialer(context, group.customerPhone) },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(22.dp))
                        Column {
                            Text(if (isTamil) "வாடிக்கையாளரை அழைக்கவும்" else "Call Customer", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E4D2B))
                            Text(if (isTamil) "தொலைபேசி எண்ணை தட்டி அழைக்கவும்" else "Tap to call using phone number", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // 6-stat summary grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.MonetizationOn, iconBg = Color(0xFFE2EFE0), iconTint = Color(0xFF1E4D2B),
                            label = if (isTamil) "மொத்த தொகை:" else "Total Amount:",
                            value = formatInr(group.totalAmount, settings.currency),
                            valueColor = Color.Black
                        )
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.AccessTime, iconBg = Color(0xFFE3F2FD), iconTint = Color(0xFF1565C0),
                            label = if (isTamil) "மொத்த நேரம்:" else "Total Time:",
                            value = totalMinutesFormatted,
                            valueColor = Color.Black
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.AccountBalanceWallet, iconBg = Color(0xFFE2EFE0), iconTint = Color(0xFF2E7D32),
                            label = if (isTamil) "கட்டினார்:" else "Paid:",
                            value = formatInr(group.totalReceived, settings.currency),
                            valueColor = Color(0xFF2E7D32)
                        )
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Warning, iconBg = Color(0xFFFFEBEE), iconTint = Color(0xFFC62828),
                            label = if (isTamil) "நிலுவை:" else "Balance Due:",
                            value = formatInr(group.totalPending, settings.currency),
                            valueColor = Color(0xFFC62828)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Agriculture, iconBg = Color(0xFFE2EFE0), iconTint = Color(0xFF1E4D2B),
                            label = if (isTamil) "டிராக்டர்:" else "Tractor:",
                            value = primaryTractor.split(" ").take(2).joinToString(" "),
                            valueColor = Color.Black
                        )
                        CustomerStatBox(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Person, iconBg = Color(0xFFF3E5F5), iconTint = Color(0xFF7B1FA2),
                            label = if (isTamil) "ஓட்டுநர்:" else "Operator:",
                            value = primaryOperator,
                            valueColor = Color.Black
                        )
                    }
                }
            }

            // WhatsApp share button
            item {
                Button(
                    onClick = {
                        val msg = buildString {
                            append("நமஸ்தே ${group.customerName},\n")
                            append("உங்கள் டிராக்டர் வேலை விவரங்கள்:\n")
                            append("மொத்தம்: ${formatInr(group.totalAmount, settings.currency)}\n")
                            append("கட்டினீர்கள்: ${formatInr(group.totalReceived, settings.currency)}\n")
                            if (group.totalPending > 0) append("நிலுவை: ${formatInr(group.totalPending, settings.currency)}\n")
                            append("- ${settings.businessName}")
                        }
                        openWhatsApp(context, group.customerPhone, msg)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isTamil) "வாட்ஸ்அப்பில் பகிரவும்" else "Share on WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // Transactions list header
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Transactions (${group.jobs.size})",
                        fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black
                    )
                    Text(
                        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(group.jobs.firstOrNull()?.let { Date(it.startTimeMillis) } ?: Date()),
                        fontSize = 10.sp, color = Color.Gray
                    )
                }
            }

            // Column headers
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(if (isTamil) "நேரம்" else "Time", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                        Text(if (isTamil) "ஓட்டுநர்" else "Operator", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(if (isTamil) "டிராக்டர்" else "Tractor (Chassis No.)", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                        Text(if (isTamil) "வேலை" else "Work / Extension", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                        Text(if (isTamil) "தொகை" else "Amount", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                        Text(if (isTamil) "நிலை" else "Status", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                    }
                }
            }

            // Each transaction row
            items(group.jobs, key = { it.id }) { job ->
                val isPaid = job.pendingAmount <= 0
                var showMenu by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(6.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Time + payment type
                            Column(modifier = Modifier.weight(1.1f)) {
                                Text(displayTimeFormat.format(Date(job.startTimeMillis)), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Cash", fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(job.operatorName.split(" ").firstOrNull() ?: job.operatorName, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(job.tractorLabel.split(" ").take(2).joinToString(""), fontSize = 10.sp, modifier = Modifier.weight(1.2f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(Localization.getWorkTypeLabel(job.workType, isTamil).split(" ").firstOrNull() ?: job.workType, fontSize = 10.sp, modifier = Modifier.weight(0.8f), maxLines = 1)
                            Text(formatInr(job.totalAmount, settings.currency), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
                            // Status badge
                            Box(modifier = Modifier.weight(0.7f)) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isPaid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                ) {
                                    Text(
                                        if (isPaid) (if (isTamil) "கட்டினார்" else "Paid") else (if (isTamil) "நிலுவை" else "Pending"),
                                        fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                        color = if (isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            // 3-dot menu
                            Box {
                                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(22.dp)) {
                                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text(if (isTamil) "விவரங்கள்" else "View Details") },
                                        onClick = { showMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (isTamil) "வாட்ஸ்அப்" else "Share via WhatsApp") },
                                        onClick = {
                                            showMenu = false
                                            val msg = "Job: ${job.workType}, Amount: ${formatInr(job.totalAmount, settings.currency)}"
                                            openWhatsApp(context, group.customerPhone, msg)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer totals
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                    border = CardDefaults.outlinedCardBorder(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isTamil) "மொத்த தொகை" else "Total Amount", fontSize = 12.sp, color = Color.Gray)
                            Text(formatInr(group.totalAmount, settings.currency), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isTamil) "நிலுவைத் தொகை" else "Pending Amount", fontSize = 12.sp, color = Color.Gray)
                            Text(formatInr(group.totalPending, settings.currency), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                        Divider(color = Color(0xFFDDDDDD))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isTamil) "பெற்ற தொகை" else "Amount Received", fontSize = 12.sp, color = Color.Gray)
                            Text(formatInr(group.totalReceived, settings.currency), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isTamil) "மொத்த செலவுகள்" else "Total Expenses", fontSize = 12.sp, color = Color.Gray)
                            Text("—", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "ⓘ ${if (isTamil) "அனைத்து தொகைகளும் தேர்ந்தெடுக்கப்பட்ட தேதி வரம்பு மற்றும் வடிகட்டிகளுக்கு கணக்கிடப்படுகின்றன." else "All amounts are calculated for the selected date range and filters."}",
                            fontSize = 9.sp, color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// Helper: format minutes to "Xh Ym"
fun formatDuration(minutes: Long): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

@Composable
fun FilterChipCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier.fillMaxWidth().height(54.dp).clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF1E4D2B))
                Column {
                    Text(label, fontSize = 9.sp, color = Color.Gray)
                    Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
        }
    }
}

@Composable
fun SummaryMetricCard(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, iconBg: Color, iconTint: Color, label: String, value: String, valueColor: Color) {
    Card(modifier = modifier.height(65.dp), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = CardDefaults.outlinedCardBorder()) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(iconBg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
            }
            Column {
                Text(label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun CustomerStatBox(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, iconBg: Color, iconTint: Color, label: String, value: String, valueColor: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), border = CardDefaults.outlinedCardBorder()) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(iconBg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(label, fontSize = 9.sp, color = Color.Gray)
                Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 2)
            }
        }
    }
}

@Composable
fun JobInfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

// Stub for PDF generation - calls existing method with available data
fun PdfGeneratorHelper.generateDetailsReportPdf(context: Context, settings: AppSettingsEntity, jobs: List<JobEntryEntity>, filterDescription: String) =
    generateExpensesReportPdf(context = context, settings = settings, expenses = emptyList(), filterDescription = filterDescription)

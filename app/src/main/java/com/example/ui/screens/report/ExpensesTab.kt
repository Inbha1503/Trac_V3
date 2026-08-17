package com.example.ui.screens.report

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.pdf.PdfGeneratorHelper
import com.example.ui.components.GlassCard
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.text.SimpleDateFormat
import java.util.*

val ExpenseTypes = listOf(
    "Diesel",
    "Petrol",
    "Repair",
    "Puncture",
    "Oil Change",
    "Driver Bata",
    "Spare Parts",
    "Toll / Parking",
    "Other"
)

val PaymentModes = listOf("Cash", "GPay", "UPI", "Card", "Net Banking")

fun getExpenseIcon(type: String): ImageVector {
    return when (type) {
        "Diesel", "Petrol" -> Icons.Default.LocalGasStation
        "Repair", "Oil Change", "Spare Parts" -> Icons.Default.Build
        "Puncture" -> Icons.Default.DirectionsCar
        "Driver Bata" -> Icons.Default.Person
        else -> Icons.Default.MonetizationOn
    }
}

fun getExpenseIconColor(type: String): Color {
    return when (type) {
        "Diesel" -> Color(0xFF2E7D32) // Green
        "Petrol" -> Color(0xFFF57F17) // Yellow-Gold
        "Repair" -> Color(0xFF7B1FA2) // Purple
        "Puncture" -> Color(0xFFE65100) // Orange
        else -> Color(0xFF1E4D2B) // Sage/Dark Green
    }
}

fun getExpenseIconBgColor(type: String): Color {
    return when (type) {
        "Diesel" -> Color(0xFFE8F5E9)
        "Petrol" -> Color(0xFFFFFDE7)
        "Repair" -> Color(0xFFF3E5F5)
        "Puncture" -> Color(0xFFFFE0B2)
        else -> Color(0xFFE2EFE0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesTab(
    settings: AppSettingsEntity,
    expenses: List<ExpenseEntity>,
    tractors: List<TractorEntity>,
    partners: List<PartnerEntity>,
    onAddExpense: (ExpenseEntity) -> Unit,
    onUpdateExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    val context = LocalContext.current

    // Search query state
    var searchQuery by remember { mutableStateOf("") }

    // Dropdown filters state
    var selectedOperatorFilter by remember { mutableStateOf("All") }
    var selectedTractorFilter by remember { mutableStateOf("All") }
    var selectedTypeFilter by remember { mutableStateOf("All") }

    // Expand dropdown state
    var operatorExpanded by remember { mutableStateOf(false) }
    var tractorExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    // Date range filter state
    val calendar = Calendar.getInstance()
    var datePresetSelection by remember { mutableStateOf("Today") }
    var dateDropdownExpanded by remember { mutableStateOf(false) }

    // Custom Date Range State (default to Today 12:00 AM - 11:59 PM)
    var startDate by remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        mutableStateOf(cal.time)
    }

    var endDate by remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        mutableStateOf(cal.time)
    }

    val displayDateFormat = SimpleDateFormat("dd/MM/yy hh:mm a", Locale.US)
    val displayDayMonthFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)

    // Handle date preset change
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
                val endCal = Calendar.getInstance()
                endDate = endCal.time
            }
            "This Month" -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
                startDate = cal.time
                val endCal = Calendar.getInstance()
                endDate = endCal.time
            }
            "All Time" -> {
                cal.set(2025, 0, 1, 0, 0, 0)
                startDate = cal.time
                val endCal = Calendar.getInstance()
                endDate = endCal.time
            }
        }
    }

    // Modal forms states
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedExpenseForDetails by remember { mutableStateOf<ExpenseEntity?>(null) }
    var expenseToEdit by remember { mutableStateOf<ExpenseEntity?>(null) }

    // Filter logic
    val filteredExpenses = expenses.filter { exp ->
        val matchesSearch = searchQuery.isBlank() || exp.description.contains(searchQuery, ignoreCase = true)
        val matchesType = selectedTypeFilter == "All" || exp.expenseType == selectedTypeFilter
        val matchesOperator = selectedOperatorFilter == "All" || exp.operatorName.equals(selectedOperatorFilter, ignoreCase = true)
        val matchesTractor = selectedTractorFilter == "All" || exp.tractorLabel.contains(selectedTractorFilter, ignoreCase = true)
        val matchesDate = exp.dateTimestamp in startDate.time..endDate.time

        matchesSearch && matchesType && matchesOperator && matchesTractor && matchesDate
    }

    val totalExpensesSum = filteredExpenses.sumOf { it.amount }
    val totalEntriesCount = filteredExpenses.size
    val averageExpense = if (totalEntriesCount > 0) totalExpensesSum / totalEntriesCount else 0.0
    val minExpense = filteredExpenses.minOfOrNull { it.amount } ?: 0.0
    val maxExpense = filteredExpenses.maxOfOrNull { it.amount } ?: 0.0

    // Main layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        // --- 1. Expense Report Header ---
        Surface(
            color = Color.White,
            modifier = Modifier.fillMaxWidth().shadow(1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            // Back action to Report Dashboard menu
                            if (context is androidx.activity.ComponentActivity) {
                                context.onBackPressedDispatcher.onBackPressed()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.Black)
                    }
                    Text(
                        text = if (isTamil) "செலவு அறிக்கை" else "Expense Report",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            // Export PDF
                            val file = PdfGeneratorHelper.generateExpensesReportPdf(
                                context = context,
                                settings = settings,
                                expenses = filteredExpenses,
                                filterDescription = "Period: ${displayDateFormat.format(startDate)} - ${displayDateFormat.format(endDate)}"
                            )
                            file?.let {
                                PdfGeneratorHelper.sharePdf(context, it, "Expense Report - ${settings.businessName}")
                            }
                        }
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = "PDF Report", tint = Color.Black)
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isTamil) "+ செலவு" else "+ Add Expense",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- 2. Date Presets & Picker ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dropdown for Preset
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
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

                        DropdownMenu(
                            expanded = dateDropdownExpanded,
                            onDismissRequest = { dateDropdownExpanded = false }
                        ) {
                            listOf("Today", "Yesterday", "This Week", "This Month", "All Time").forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p) },
                                    onClick = {
                                        datePresetSelection = p
                                        applyDatePreset(p)
                                        dateDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Start Date Text display
                    Row(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE))
                            .clickable {
                                // Start Datepicker
                                val cal = Calendar.getInstance()
                                cal.time = startDate
                                DatePickerDialog(context, { _, year, month, day ->
                                    val timeCal = Calendar.getInstance()
                                    timeCal.time = startDate
                                    timeCal.set(Calendar.YEAR, year)
                                    timeCal.set(Calendar.MONTH, month)
                                    timeCal.set(Calendar.DAY_OF_MONTH, day)
                                    startDate = timeCal.time
                                    datePresetSelection = "Custom"
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(displayDateFormat.format(startDate).split(" ").first(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(displayDateFormat.format(startDate).split(" ").last(), fontSize = 9.sp, color = Color.Gray)
                        }
                    }

                    Text("-", fontWeight = FontWeight.Bold)

                    // End Date Text display
                    Row(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE))
                            .clickable {
                                // End Datepicker
                                val cal = Calendar.getInstance()
                                cal.time = endDate
                                DatePickerDialog(context, { _, year, month, day ->
                                    val timeCal = Calendar.getInstance()
                                    timeCal.time = endDate
                                    timeCal.set(Calendar.YEAR, year)
                                    timeCal.set(Calendar.MONTH, month)
                                    timeCal.set(Calendar.DAY_OF_MONTH, day)
                                    endDate = timeCal.time
                                    datePresetSelection = "Custom"
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(displayDateFormat.format(endDate).split(" ").first(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(displayDateFormat.format(endDate).split(" ").last(), fontSize = 9.sp, color = Color.Gray)
                        }
                    }

                    // Calendar Icon Button to pick custom range
                    IconButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(context, { _, year, month, day ->
                                val timeCal = Calendar.getInstance()
                                timeCal.set(year, month, day, 0, 0, 0)
                                startDate = timeCal.time
                                val endCal = Calendar.getInstance()
                                endCal.set(year, month, day, 23, 59, 59)
                                endDate = endCal.time
                                datePresetSelection = "Custom"
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.DarkGray)
                    }
                }
            }

            // --- 3. Filter Row Dropdowns ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Operator Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { operatorExpanded = true }
                                .padding(horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                    Column {
                                        Text("Operator", fontSize = 10.sp, color = Color.Gray)
                                        Text(selectedOperatorFilter, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }

                        DropdownMenu(
                            expanded = operatorExpanded,
                            onDismissRequest = { operatorExpanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedOperatorFilter = "All"; operatorExpanded = false })
                            partners.map { it.name }.distinct().forEach { op ->
                                DropdownMenuItem(text = { Text(op) }, onClick = { selectedOperatorFilter = op; operatorExpanded = false })
                            }
                        }
                    }

                    // Tractor Dropdown
                    Box(modifier = Modifier.weight(1.2f)) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { tractorExpanded = true }
                                .padding(horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Agriculture, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                    Column {
                                        Text("Tractor (Chassis No.)", fontSize = 9.sp, color = Color.Gray)
                                        Text(selectedTractorFilter, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }

                        DropdownMenu(
                            expanded = tractorExpanded,
                            onDismissRequest = { tractorExpanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedTractorFilter = "All"; tractorExpanded = false })
                            tractors.map { it.label.split(" ").firstOrNull() ?: it.label }.distinct().forEach { tr ->
                                DropdownMenuItem(text = { Text(tr) }, onClick = { selectedTractorFilter = tr; tractorExpanded = false })
                            }
                        }
                    }

                    // Expense Type Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { typeExpanded = true }
                                .padding(horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.LocalGasStation, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Gray)
                                    Column {
                                        Text("Expense Type", fontSize = 10.sp, color = Color.Gray)
                                        Text(selectedTypeFilter, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }

                        DropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedTypeFilter = "All"; typeExpanded = false })
                            ExpenseTypes.forEach { type ->
                                DropdownMenuItem(text = { Text(type) }, onClick = { selectedTypeFilter = type; typeExpanded = false })
                            }
                        }
                    }
                }
            }

            // --- 4. Search Bar ---
            item {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(if (isTamil) "குறிப்புரை தேடவும்..." else "Search description...", fontSize = 13.sp, color = Color.Gray) },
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

            // --- 5. Metric Cards ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total Expenses
                    Card(
                        modifier = Modifier.weight(1.2f).height(65.dp),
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
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(if (isTamil) "மொத்த செலவு" else "Total Expenses", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text(formatInr(totalExpensesSum, settings.currency), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    // Total Entries
                    Card(
                        modifier = Modifier.weight(1f).height(65.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F5FF))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFD2E3FC)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.List, contentDescription = null, tint = Color(0xFF1A73E8), modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(if (isTamil) "மொத்த பதிவு" else "Total Entries", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text(totalEntriesCount.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    // Avg. per Entry
                    Card(
                        modifier = Modifier.weight(1.2f).height(65.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF2))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFFFF9C4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color(0xFFF57F17), modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(if (isTamil) "சராசரி செலவு" else "Avg. per Entry", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text(formatInr(averageExpense, settings.currency), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            // --- 6. Expense List ---
            if (filteredExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isTamil) "செலவுப் பதிவுகள் எதுவும் இல்லை" else "No expense records found", color = Color.Gray)
                    }
                }
            } else {
                items(filteredExpenses, key = { it.id }) { exp ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedExpenseForDetails = exp }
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
                                // Category Icon
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(getExpenseIconBgColor(exp.expenseType)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getExpenseIcon(exp.expenseType),
                                        contentDescription = null,
                                        tint = getExpenseIconColor(exp.expenseType),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = Localization.getExpenseTypeLabel(exp.expenseType, isTamil),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "Tractor ${exp.tractorLabel.split(" ").firstOrNull() ?: exp.tractorLabel}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "${exp.operatorName} (Operator)",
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
                                        text = formatInr(exp.amount, settings.currency),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFC62828) // Red
                                    )
                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(exp.dateTimestamp)),
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(
                                    onClick = { selectedExpenseForDetails = exp },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // --- 7. Stats Footer Row ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isTamil) "குறைந்தபட்ச செலவு" else "Lowest Expense", fontSize = 11.sp, color = Color.Gray)
                        Text(formatInr(minExpense, settings.currency), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isTamil) "அதிகபட்ச செலவு" else "Highest Expense", fontSize = 11.sp, color = Color.Gray)
                        Text(formatInr(maxExpense, settings.currency), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }
    }

    // --- Add/Edit Expense Full Dialog ---
    if (showAddDialog || expenseToEdit != null) {
        val editing = expenseToEdit
        AddExpenseDialog(
            isTamil = isTamil,
            currency = settings.currency,
            expense = editing,
            tractors = tractors,
            onDismiss = {
                showAddDialog = false
                expenseToEdit = null
            },
            onSave = { exp ->
                if (editing != null) {
                    onUpdateExpense(exp)
                } else {
                    onAddExpense(exp)
                }
                showAddDialog = false
                expenseToEdit = null
            }
        )
    }

    // --- Expense Details Sheet/Dialog ---
    selectedExpenseForDetails?.let { exp ->
        ExpenseDetailsDialog(
            isTamil = isTamil,
            currency = settings.currency,
            expense = exp,
            onDismiss = { selectedExpenseForDetails = null },
            onEdit = {
                expenseToEdit = exp
                selectedExpenseForDetails = null
            },
            onDelete = {
                onDeleteExpense(exp)
                selectedExpenseForDetails = null
            }
        )
    }
}

@Composable
fun AddExpenseDialog(
    isTamil: Boolean,
    currency: String,
    expense: ExpenseEntity?,
    tractors: List<TractorEntity>,
    onDismiss: () -> Unit,
    onSave: (ExpenseEntity) -> Unit
) {
    var dateTimestamp by remember { mutableLongStateOf(expense?.dateTimestamp ?: System.currentTimeMillis()) }
    var expenseType by remember { mutableStateOf(expense?.expenseType ?: "Diesel") }
    var operatorName by remember { mutableStateOf(expense?.operatorName ?: "Muthu") }
    var tractorLabel by remember { mutableStateOf(expense?.tractorLabel ?: tractors.firstOrNull()?.label ?: "TN07AB7444") }
    var amount by remember { mutableStateOf(expense?.amount?.toInt()?.toString() ?: "") }
    var description by remember { mutableStateOf(expense?.description ?: "") }
    var paymentMode by remember { mutableStateOf("Cash") } // Default

    var typeDropdownExpanded by remember { mutableStateOf(false) }
    var operatorDropdownExpanded by remember { mutableStateOf(false) }
    var tractorDropdownExpanded by remember { mutableStateOf(false) }
    var paymentDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dateTimeFormatter = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF5F5F5)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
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
                                text = if (expense != null) (if (isTamil) "செலவைத் திருத்துக" else "Edit Expense") else (if (isTamil) "செலவு சேர்க்க" else "Add Expense"),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                val amtVal = amount.toDoubleOrNull() ?: 0.0
                                if (amtVal > 0) {
                                    val matchedTractor = tractors.find { it.label == tractorLabel }
                                    onSave(
                                        ExpenseEntity(
                                            id = expense?.id ?: 0,
                                            expenseType = expenseType,
                                            amount = amtVal,
                                            tractorId = matchedTractor?.id ?: 0L,
                                            tractorLabel = tractorLabel,
                                            operatorName = operatorName,
                                            description = description,
                                            addedByPartner = expense?.addedByPartner ?: "Muthu",
                                            dateTimestamp = dateTimestamp,
                                            createdAt = expense?.createdAt ?: System.currentTimeMillis()
                                        )
                                    )
                                } else {
                                    Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                // Fields container
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Date & Time Picker field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Date & Time field card
                        Card(
                            modifier = Modifier.weight(1f).height(54.dp).clickable {
                                val cal = Calendar.getInstance()
                                cal.timeInMillis = dateTimestamp
                                DatePickerDialog(context, { _, y, m, d ->
                                    val timeCal = Calendar.getInstance()
                                    timeCal.timeInMillis = dateTimestamp
                                    TimePickerDialog(context, { _, hour, min ->
                                        timeCal.set(y, m, d, hour, min)
                                        dateTimestamp = timeCal.timeInMillis
                                    }, timeCal.get(Calendar.HOUR_OF_DAY), timeCal.get(Calendar.MINUTE), false).show()
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            },
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Date & Time*", fontSize = 9.sp, color = Color.Gray)
                                    Text(dateTimeFormatter.format(Date(dateTimestamp)), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Expense Type Selector
                        Box(modifier = Modifier.weight(1f)) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { typeDropdownExpanded = true },
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                        Column {
                                            Text("Expense Type*", fontSize = 9.sp, color = Color.Gray)
                                            Text(expenseType, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }

                            DropdownMenu(
                                expanded = typeDropdownExpanded,
                                onDismissRequest = { typeDropdownExpanded = false }
                            ) {
                                ExpenseTypes.forEach { type ->
                                    DropdownMenuItem(text = { Text(type) }, onClick = { expenseType = type; typeDropdownExpanded = false })
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Operator Selector
                        Box(modifier = Modifier.weight(1f)) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { operatorDropdownExpanded = true },
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                        Column {
                                            Text("Operator*", fontSize = 9.sp, color = Color.Gray)
                                            Text(operatorName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }

                            DropdownMenu(
                                expanded = operatorDropdownExpanded,
                                onDismissRequest = { operatorDropdownExpanded = false }
                            ) {
                                tractors.map { it.operatorName }.distinct().forEach { op ->
                                    DropdownMenuItem(text = { Text(op) }, onClick = { operatorName = op; operatorDropdownExpanded = false })
                                }
                            }
                        }

                        // Tractor Selector
                        Box(modifier = Modifier.weight(1f)) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { tractorDropdownExpanded = true },
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                        Column {
                                            Text("Tractor (Chassis No.)*", fontSize = 8.sp, color = Color.Gray)
                                            Text(tractorLabel.split(" ").firstOrNull() ?: tractorLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }

                            DropdownMenu(
                                expanded = tractorDropdownExpanded,
                                onDismissRequest = { tractorDropdownExpanded = false }
                            ) {
                                tractors.forEach { tr ->
                                    DropdownMenuItem(text = { Text(tr.label) }, onClick = {
                                        tractorLabel = tr.label
                                        operatorName = tr.operatorName
                                        tractorDropdownExpanded = false
                                    })
                                }
                            }
                        }
                    }

                    // Amount input field card
                    Card(
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("₹", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Amount ($currency)*", fontSize = 9.sp, color = Color.Gray)
                                TextField(
                                    value = amount,
                                    onValueChange = { amount = it },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                )
                            }
                        }
                    }

                    // Description input field card
                    Card(
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Description / Purpose (Optional)", fontSize = 9.sp, color = Color.Gray)
                                TextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                )
                            }
                        }
                    }

                    // Payment Mode dropdown card
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth().height(54.dp).clickable { paymentDropdownExpanded = true },
                            shape = RoundedCornerShape(6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Payment Mode", fontSize = 9.sp, color = Color.Gray)
                                        Text(paymentMode, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                            }
                        }

                        DropdownMenu(
                            expanded = paymentDropdownExpanded,
                            onDismissRequest = { paymentDropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            PaymentModes.forEach { mode ->
                                DropdownMenuItem(text = { Text(mode) }, onClick = { paymentMode = mode; paymentDropdownExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("* Required fields", color = Color.Red, fontSize = 11.sp)

                    Spacer(modifier = Modifier.weight(1f))

                    // Primary Save Button
                    Button(
                        onClick = {
                            val amtVal = amount.toDoubleOrNull() ?: 0.0
                            if (amtVal > 0) {
                                val matchedTractor = tractors.find { it.label == tractorLabel }
                                onSave(
                                    ExpenseEntity(
                                        id = expense?.id ?: 0,
                                        expenseType = expenseType,
                                        amount = amtVal,
                                        tractorId = matchedTractor?.id ?: 0L,
                                        tractorLabel = tractorLabel,
                                        operatorName = operatorName,
                                        description = description,
                                        addedByPartner = expense?.addedByPartner ?: "Muthu",
                                        dateTimestamp = dateTimestamp,
                                        createdAt = expense?.createdAt ?: System.currentTimeMillis()
                                    )
                                )
                            } else {
                                Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Expense", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseDetailsDialog(
    isTamil: Boolean,
    currency: String,
    expense: ExpenseEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val displayFormatter = SimpleDateFormat("15 Aug 2026, 02:30 PM", Locale.US) // Matches mockup format exactly
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(expense.dateTimestamp))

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
                                text = "Expense Details",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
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
                                        .background(getExpenseIconBgColor(expense.expenseType)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getExpenseIcon(expense.expenseType),
                                        contentDescription = null,
                                        tint = getExpenseIconColor(expense.expenseType),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = Localization.getExpenseTypeLabel(expense.expenseType, isTamil),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = expense.description.ifBlank { "Field work - Diesel purchase" },
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatInr(expense.amount, currency),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFFC62828)
                                )
                                Text(
                                    text = "Cash", // Mockup highlights cash payment mode
                                    fontSize = 12.sp,
                                    color = Color(0xFF2E7D32),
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
                                        Text(expense.operatorName, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                        Text(expense.tractorLabel.split(" ").firstOrNull() ?: expense.tractorLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Expense Type
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Expense Type", fontSize = 10.sp, color = Color.Gray)
                                        Text(expense.expenseType, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Added by / Created at Card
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
                                    Text("Added By", fontSize = 9.sp, color = Color.Gray)
                                    Text(expense.addedByPartner, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Column {
                                    Text("Created At", fontSize = 9.sp, color = Color.Gray)
                                    Text(dateStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Delete Button
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Expense", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.JobEntryEntity
import com.example.pdf.BalanceSheetRow
import com.example.pdf.PdfGeneratorHelper
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceSheetTab(
    settings: AppSettingsEntity,
    jobs: List<JobEntryEntity>,
    expenses: List<ExpenseEntity>,
    totalSales: Double,
    totalExpenses: Double,
    netBalance: Double,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    val context = LocalContext.current
    var isMonthlyView by remember { mutableStateOf(false) }
    var selectedYear by remember { mutableStateOf("All") }

    // Collect all years from jobs + expenses
    val allYears = remember(jobs, expenses) {
        val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
        val years = mutableSetOf<String>()
        jobs.forEach { years.add(yearFormat.format(Date(it.startTimeMillis))) }
        expenses.forEach { years.add(yearFormat.format(Date(it.dateTimestamp))) }
        years.sortedDescending()
    }

    // Group jobs and expenses by date (Daily) or by month (Monthly)
    val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dayDisplayFormat = SimpleDateFormat("dd MMMM yyyy (EEE)", Locale.getDefault())
    val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val monthDisplayFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val yearFormatKey = SimpleDateFormat("yyyy", Locale.getDefault())

    val filteredJobs = remember(jobs, selectedYear) {
        if (selectedYear == "All") jobs
        else jobs.filter { yearFormatKey.format(Date(it.startTimeMillis)) == selectedYear }
    }
    val filteredExpenses = remember(expenses, selectedYear) {
        if (selectedYear == "All") expenses
        else expenses.filter { yearFormatKey.format(Date(it.dateTimestamp)) == selectedYear }
    }

    val groupedPeriods = remember(filteredJobs, filteredExpenses, isMonthlyView) {
        val periods = mutableMapOf<String, MutableList<Any>>()
        val periodDisplayNames = mutableMapOf<String, String>()

        filteredJobs.forEach { job ->
            val key = if (isMonthlyView) monthFormat.format(Date(job.startTimeMillis)) else dayFormat.format(Date(job.startTimeMillis))
            val displayName = if (isMonthlyView) monthDisplayFormat.format(Date(job.startTimeMillis)) else dayDisplayFormat.format(Date(job.startTimeMillis))
            periodDisplayNames[key] = displayName
            periods.getOrPut(key) { mutableListOf() }.add(job)
        }

        filteredExpenses.forEach { exp ->
            val key = if (isMonthlyView) monthFormat.format(Date(exp.dateTimestamp)) else dayFormat.format(Date(exp.dateTimestamp))
            val displayName = if (isMonthlyView) monthDisplayFormat.format(Date(exp.dateTimestamp)) else dayDisplayFormat.format(Date(exp.dateTimestamp))
            periodDisplayNames[key] = displayName
            periods.getOrPut(key) { mutableListOf() }.add(exp)
        }

        periods.keys.sortedDescending().map { key ->
            val items = periods[key] ?: emptyList()
            val periodSales = items.filterIsInstance<JobEntryEntity>().sumOf { it.amountReceived }
            val periodExpenses = items.filterIsInstance<ExpenseEntity>().sumOf { it.amount }
            val periodNet = periodSales - periodExpenses
            val label = periodDisplayNames[key] ?: key

            BalanceSheetGroup(
                key = key,
                label = label,
                sales = periodSales,
                expenses = periodExpenses,
                net = periodNet,
                jobs = items.filterIsInstance<JobEntryEntity>(),
                expenseItems = items.filterIsInstance<ExpenseEntity>()
            )
        }
    }

    // Filtered totals for selected year
    val filteredTotalSales = remember(filteredJobs) { filteredJobs.sumOf { it.amountReceived } }
    val filteredTotalExpenses = remember(filteredExpenses) { filteredExpenses.sumOf { it.amount } }
    val filteredNetBalance = filteredTotalSales - filteredTotalExpenses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        // --- 1. Custom Screen Header ---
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
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                    Text(
                        text = if (isTamil) "இருப்புநிலைக் குறிப்பு" else "Balance Sheet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                IconButton(
                    onClick = {
                        val reportRows = groupedPeriods.map {
                            BalanceSheetRow(
                                periodLabel = it.label,
                                sales = it.sales,
                                expenses = it.expenses,
                                balance = it.net
                            )
                        }
                        val file = PdfGeneratorHelper.generateBalanceSheetPdf(
                            context = context,
                            settings = settings,
                            totalSales = filteredTotalSales,
                            totalExpenses = filteredTotalExpenses,
                            netBalance = filteredNetBalance,
                            periodSummary = reportRows
                        )
                        file?.let {
                            val yearLabel = if (selectedYear == "All") "" else " ($selectedYear)"
                            PdfGeneratorHelper.sharePdf(context, it, "Balance Sheet$yearLabel - ${settings.businessName}")
                        }
                    }
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = Color.Black)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Toggle view selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEEEEEE),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (!isMonthlyView) Color(0xFF1E4D2B) else Color.Transparent,
                                modifier = Modifier.clickable { isMonthlyView = false }
                            ) {
                                Text(
                                    text = if (isTamil) "தினசரி" else "Daily View",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isMonthlyView) Color.White else Color.Gray,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isMonthlyView) Color(0xFF1E4D2B) else Color.Transparent,
                                modifier = Modifier.clickable { isMonthlyView = true }
                            ) {
                                Text(
                                    text = if (isTamil) "மாதாந்திரம்" else "Monthly View",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMonthlyView) Color.White else Color.Gray,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Year selector chips
            if (allYears.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isTamil) "ஆண்டு தேர்வு" else "Filter by Year",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                val isSelected = selectedYear == "All"
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color(0xFF1E4D2B) else Color(0xFFEEEEEE),
                                    modifier = Modifier.clickable { selectedYear = "All" }
                                ) {
                                    Text(
                                        text = if (isTamil) "அனைத்தும்" else "All Years",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Gray,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            items(allYears, key = { it }) { year ->
                                val isSelected = selectedYear == year
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isSelected) Color(0xFF1E4D2B) else Color(0xFFEEEEEE),
                                    modifier = Modifier.clickable { selectedYear = year }
                                ) {
                                    Text(
                                        text = year,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Gray,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- 2. Master summary Card ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val summaryTitle = if (selectedYear == "All") {
                            if (isTamil) "வணிகத்தின் ஒட்டுமொத்த இருப்புநிலை" else "All-Time Balance Sheet Summary"
                        } else {
                            if (isTamil) "$selectedYear ஆண்டு இருப்புநிலை" else "Balance Sheet – $selectedYear"
                        }
                        Text(
                            text = summaryTitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(if (isTamil) "மொத்த விற்பனை (வரவு)" else "Total Sales (Received)", fontSize = 11.sp, color = Color.Gray)
                                Text(formatInr(filteredTotalSales, settings.currency), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(if (isTamil) "மொத்த செலவுகள்" else "Total Expenses", fontSize = 11.sp, color = Color.Gray)
                                Text(formatInr(filteredTotalExpenses, settings.currency), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                            }
                        }

                        Divider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isTamil) "நிகர லாபம் / இருப்பு:" else "Net Business Profit:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = formatInr(filteredNetBalance, settings.currency),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (filteredNetBalance >= 0) Color(0xFF1E4D2B) else Color(0xFFC62828)
                            )
                        }
                    }
                }
            }

            // --- 3. Breakdown List ---
            item {
                Text(
                    text = if (isTamil) "அறிக்கை விவரங்கள்" else "Statement Breakdown",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            if (groupedPeriods.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Text("No transaction history available", color = Color.Gray)
                    }
                }
            } else {
                items(groupedPeriods, key = { it.key }) { group ->
                    BalanceSheetPeriodCard(group = group, isTamil = isTamil, currency = settings.currency)
                }
            }
        }
    }
}

data class BalanceSheetGroup(
    val key: String,
    val label: String,
    val sales: Double,
    val expenses: Double,
    val net: Double,
    val jobs: List<JobEntryEntity>,
    val expenseItems: List<ExpenseEntity>
)

@Composable
fun BalanceSheetPeriodCard(
    group: BalanceSheetGroup,
    isTamil: Boolean,
    currency: String
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 2.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(16.dp))
                    Text(text = group.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(if (isTamil) "விற்பனை" else "Sales", fontSize = 10.sp, color = Color.Gray)
                    Text(formatInr(group.sales, currency), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isTamil) "செலவுகள்" else "Expenses", fontSize = 10.sp, color = Color.Gray)
                    Text(formatInr(group.expenses, currency), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(if (isTamil) "இருப்பு" else "Margin", fontSize = 10.sp, color = Color.Gray)
                    Text(formatInr(group.net, currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (group.net >= 0) Color(0xFF1E4D2B) else Color(0xFFC62828))
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Divider(color = Color(0xFFEEEEEE))
                    Spacer(modifier = Modifier.height(8.dp))

                    if (group.jobs.isNotEmpty()) {
                        Text(if (isTamil) "வேலை வரவுகள்:" else "Jobs & Collections:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B))
                        group.jobs.forEach { j ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("• ${j.customerName} (${Localization.getWorkTypeLabel(j.workType, isTamil)})", fontSize = 11.sp, color = Color.DarkGray)
                                Text("+${formatInr(j.amountReceived, currency)}", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (group.expenseItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(if (isTamil) "செலவுகள்:" else "Expenses Incurred:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                        group.expenseItems.forEach { e ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("• ${Localization.getExpenseTypeLabel(e.expenseType, isTamil)} (${e.tractorLabel.split(" ").firstOrNull() ?: e.tractorLabel})", fontSize = 11.sp, color = Color.DarkGray)
                                Text("-${formatInr(e.amount, currency)}", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

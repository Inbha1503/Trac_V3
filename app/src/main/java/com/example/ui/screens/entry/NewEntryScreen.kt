package com.example.ui.screens.entry

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.CustomerEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.TractorEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.cleanPhoneNumber
import com.example.ui.components.formatInr
import com.example.ui.components.isValid10DigitPhoneNumber
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.text.SimpleDateFormat
import java.util.*

data class FixedWorkType(val en: String, val ta: String)

val FIXED_WORK_TYPES = listOf(
    FixedWorkType("Rotavator", "ரோட்டாவேட்டர்"),
    FixedWorkType("5 Claws", "5 கலப்பை"),
    FixedWorkType("9 Claws", "9 கலப்பை"),
    FixedWorkType("Loader", "லோடர்"),
    FixedWorkType("Ploughing", "உழவு"),
    FixedWorkType("Harvester", "அறுவடை இயந்திரம்")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEntryScreen(
    settings: AppSettingsEntity,
    tractors: List<TractorEntity>,
    customers: List<CustomerEntity>,
    onSaveJob: (JobEntryEntity, ExpenseEntity?, onReset: () -> Unit) -> Unit,
    onUpdateLockedTractor: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val isTamil = settings.language.equals("TA", ignoreCase = true)

    var isReviewScreenVisible by remember { mutableStateOf(false) }

    // State fields
    val currentPartnerName = settings.activePartnerName
    var isTractorLocked by remember { mutableStateOf(settings.lockedTractorLabel.isNotBlank()) }
    var selectedTractor by remember(settings.lockedTractorLabel, tractors) {
        val initial = if (settings.lockedTractorLabel.isNotBlank()) {
            settings.lockedTractorLabel
        } else {
            tractors.firstOrNull()?.label ?: "Mahindra 575 DI"
        }
        mutableStateOf(initial)
    }
    var selectedWorkType by remember { mutableStateOf(FIXED_WORK_TYPES.first().en) }
    var tractorDropdownExpanded by remember { mutableStateOf(false) }
    var workTypeDropdownExpanded by remember { mutableStateOf(false) }

    // Customer
    var customerNameInput by remember { mutableStateOf("") }
    var customerPhoneInput by remember { mutableStateOf("") }
    var customerLocationInput by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }

    // Validation
    var customerNameError by remember { mutableStateOf(false) }
    var hourlyRateError by remember { mutableStateOf(false) }
    var amountReceivedError by remember { mutableStateOf(false) }

    // Duration & Timing
    var isDirectDurationMode by remember { mutableStateOf(false) }
    var manualHoursInput by remember { mutableStateOf("2") }
    var manualMinutesInput by remember { mutableStateOf("30") }

    var startHour by remember { mutableIntStateOf(8) }
    var startMinute by remember { mutableIntStateOf(0) }
    var endHour by remember { mutableIntStateOf(10) }
    var endMinute by remember { mutableIntStateOf(30) }

    val computedDurationMinutes = if (isDirectDurationMode) {
        val h = manualHoursInput.toIntOrNull() ?: 0
        val m = manualMinutesInput.toIntOrNull() ?: 0
        (h * 60 + m).coerceAtLeast(1)
    } else {
        val totalStart = startHour * 60 + startMinute
        val totalEnd = endHour * 60 + endMinute
        val diff = if (totalEnd >= totalStart) totalEnd - totalStart else (1440 - totalStart + totalEnd)
        diff.coerceAtLeast(1)
    }

    // Payment details
    var hourlyRateInput by remember { mutableStateOf(settings.defaultHourlyRate.toInt().toString()) }
    val hourlyRate = hourlyRateInput.toDoubleOrNull() ?: settings.defaultHourlyRate
    val calculatedWorkAmount = (computedDurationMinutes / 60.0) * hourlyRate

    var customWorkAmountInput by remember { mutableStateOf("") }
    val baseWorkAmount = customWorkAmountInput.toDoubleOrNull() ?: calculatedWorkAmount

    var extraChargesInput by remember { mutableStateOf("") }
    val extraCharges = extraChargesInput.toDoubleOrNull() ?: 0.0

    val finalTotalAmount = baseWorkAmount + extraCharges
    var amountReceivedInput by remember { mutableStateOf("") }
    val amountReceived = amountReceivedInput.toDoubleOrNull() ?: 0.0
    val pendingAmount = (finalTotalAmount - amountReceived).coerceAtLeast(0.0)

    // Optional Linked Expense
    var includeLinkedExpense by remember { mutableStateOf(false) }
    var linkedExpenseAmountInput by remember { mutableStateOf("") }
    var linkedExpenseDescriptionInput by remember { mutableStateOf("") }

    val suggestions = remember(customerNameInput, customers) {
        if (customerNameInput.isBlank()) emptyList()
        else customers.filter { it.name.contains(customerNameInput, ignoreCase = true) }.take(3)
    }

    val resetForm = {
        customerNameInput = ""
        customerPhoneInput = ""
        customerLocationInput = ""
        amountReceivedInput = ""
        customWorkAmountInput = ""
        extraChargesInput = ""
        includeLinkedExpense = false
        linkedExpenseAmountInput = ""
        linkedExpenseDescriptionInput = ""
        isReviewScreenVisible = false
    }

    if (isReviewScreenVisible) {
        // --- Redesigned Review Screen (Confirmation) ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9F9))
        ) {
            Surface(
                color = Color(0xFF1E4D2B),
                modifier = Modifier.fillMaxWidth().shadow(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isReviewScreenVisible = false }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTamil) "வேலை பதிவை சரிபார்க்கவும்" else "Review & Confirm Work",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    // Highlights Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(if (isTamil) "வாடிக்கையாளர்" else "Customer", fontSize = 11.sp, color = Color.Gray)
                                    Text(customerNameInput, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(if (isTamil) "மொத்த தொகை" else "Total Bill", fontSize = 11.sp, color = Color.Gray)
                                    Text(formatInr(finalTotalAmount, settings.currency), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E4D2B))
                                }
                            }
                        }
                    }
                }

                item {
                    // Grid details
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
                                Row(modifier = Modifier.weight(1.2f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Tractor", fontSize = 9.sp, color = Color.Gray)
                                        Text(selectedTractor.split(" ").first(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Work Type", fontSize = 9.sp, color = Color.Gray)
                                        Text(selectedWorkType, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Divider(color = Color(0xFFEEEEEE))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.weight(1.2f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Duration", fontSize = 9.sp, color = Color.Gray)
                                        Text(String.format(Locale.US, "%.1f hrs (%d mins)", computedDurationMinutes / 60.0, computedDurationMinutes), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Operator", fontSize = 9.sp, color = Color.Gray)
                                        Text(currentPartnerName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    // Payment Summary
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF2)),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isTamil) "வேலைத் தொகை:" else "Base Work Amount:", fontSize = 12.sp, color = Color.DarkGray)
                                Text(formatInr(baseWorkAmount, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            if (extraCharges > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (isTamil) "கூடுதல் கட்டணம்:" else "Extra Charges:", fontSize = 12.sp, color = Color.DarkGray)
                                    Text(formatInr(extraCharges, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isTamil) "பெற்ற தொகை:" else "Amount Received:", fontSize = 12.sp, color = Color(0xFF2E7D32))
                                Text(formatInr(amountReceived, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                            Divider(color = Color(0xFFEEEEEE))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (isTamil) "மீதமுள்ள நிலுவை:" else "Remaining Due:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pendingAmount > 0) Color.Red else Color(0xFF1E4D2B)
                                )
                                Text(
                                    text = formatInr(pendingAmount, settings.currency),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pendingAmount > 0) Color.Red else Color(0xFF1E4D2B)
                                )
                            }
                        }
                    }
                }

                if (includeLinkedExpense) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Linked Expense (Diesel/Bata)", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(linkedExpenseDescriptionInput.ifBlank { "Diesel Purchase" }, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(formatInr(linkedExpenseAmountInput.toDoubleOrNull() ?: 0.0, settings.currency), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            val customerPhoneCleaned = cleanPhoneNumber(customerPhoneInput)
                            val jobEntry = JobEntryEntity(
                                customerId = 0L,
                                customerName = customerNameInput.trim(),
                                customerPhone = customerPhoneCleaned,
                                customerLocation = customerLocationInput.trim(),
                                operatorName = currentPartnerName,
                                tractorId = 0L,
                                tractorLabel = selectedTractor,
                                workType = selectedWorkType,
                                startTimeMillis = System.currentTimeMillis() - computedDurationMinutes * 60000L,
                                endTimeMillis = System.currentTimeMillis(),
                                durationMinutes = computedDurationMinutes.toLong(),
                                hourlyRate = hourlyRate,
                                totalAmount = finalTotalAmount,
                                amountReceived = amountReceived,
                                pendingAmount = pendingAmount,
                                addedByPartner = currentPartnerName,
                                notes = if (isDirectDurationMode) "Direct Duration Mode Input" else "Manual Clock Range Work Entry",
                                createdAt = System.currentTimeMillis()
                            )

                            val expenseEntity = if (includeLinkedExpense) {
                                val expenseAmountVal = linkedExpenseAmountInput.toDoubleOrNull() ?: 0.0
                                ExpenseEntity(
                                    expenseType = "Diesel",
                                    amount = expenseAmountVal,
                                    tractorId = 0L,
                                    tractorLabel = selectedTractor,
                                    operatorName = currentPartnerName,
                                    description = linkedExpenseDescriptionInput.ifBlank { "Linked job diesel purchase" },
                                    addedByPartner = currentPartnerName,
                                    dateTimestamp = System.currentTimeMillis(),
                                    createdAt = System.currentTimeMillis()
                                )
                            } else null

                            onSaveJob(jobEntry, expenseEntity) {
                                resetForm()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isTamil) "வேலையைச் சேமிக்கவும்" else "Confirm & Save Entry", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    } else {
        // --- New Work Entry Form ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9F9))
        ) {
            // Header bar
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
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2EFE0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = if (isTamil) "புதிய வேலை பதிவு" else "New Work Entry",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    // Reset form link
                    Text(
                        text = if (isTamil) "மீட்டமை" else "Reset",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { resetForm() }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().weight(1f).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Tractor & Work Type selector
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(if (isTamil) "சாதனம் & வேலை வகை" else "Fleet & Work Specifications", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Tractor dropdown
                                Box(modifier = Modifier.weight(1f)) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth().height(52.dp).clickable { if (!isTractorLocked) tractorDropdownExpanded = true },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                                Column {
                                                    Text("Tractor*", fontSize = 8.sp, color = Color.Gray)
                                                    Text(selectedTractor.split(" ").first(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (!isTractorLocked) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                            } else {
                                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = tractorDropdownExpanded,
                                        onDismissRequest = { tractorDropdownExpanded = false }
                                    ) {
                                        tractors.forEach { tr ->
                                            DropdownMenuItem(text = { Text(tr.label) }, onClick = {
                                                selectedTractor = tr.label
                                                tractorDropdownExpanded = false
                                            })
                                        }
                                    }
                                }

                                // Work type dropdown
                                Box(modifier = Modifier.weight(1f)) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth().height(52.dp).clickable { workTypeDropdownExpanded = true },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                                Column {
                                                    Text("Work Type*", fontSize = 8.sp, color = Color.Gray)
                                                    Text(selectedWorkType, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = workTypeDropdownExpanded,
                                        onDismissRequest = { workTypeDropdownExpanded = false }
                                    ) {
                                        FIXED_WORK_TYPES.forEach { wt ->
                                            DropdownMenuItem(text = { Text(wt.en) }, onClick = {
                                                selectedWorkType = wt.en
                                                workTypeDropdownExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Customer details Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (isTamil) "வாடிக்கையாளர் விவரங்கள்" else "Customer Information", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                            // Customer Name
                            Card(
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Customer Name*", fontSize = 8.sp, color = Color.Gray)
                                        TextField(
                                            value = customerNameInput,
                                            onValueChange = {
                                                customerNameInput = it
                                                showSuggestions = true
                                                if (customerNameError && it.isNotBlank()) {
                                                    customerNameError = false
                                                }
                                            },
                                            singleLine = true,
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent
                                            ),
                                            modifier = Modifier.fillMaxWidth().height(34.dp)
                                        )
                                    }
                                }
                            }

                            // Suggestions list
                            if (showSuggestions && suggestions.isNotEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F5FF))
                                ) {
                                    Column {
                                        suggestions.forEach { sugg ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        customerNameInput = sugg.name
                                                        customerPhoneInput = sugg.phone
                                                        customerLocationInput = sugg.location
                                                        showSuggestions = false
                                                    }
                                                    .padding(10.dp)
                                            ) {
                                                Text(sugg.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("(${sugg.location})", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }
                                    }
                                }
                            }

                            // Phone & Location row
                            val isPhoneInvalid = customerPhoneInput.isNotBlank() && !isValid10DigitPhoneNumber(customerPhoneInput)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Phone number card
                                Card(
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Phone Number", fontSize = 8.sp, color = Color.Gray)
                                            TextField(
                                                value = customerPhoneInput,
                                                onValueChange = { customerPhoneInput = it },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            )
                                        }
                                    }
                                }

                                // Location card
                                Card(
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Location / Village", fontSize = 8.sp, color = Color.Gray)
                                            TextField(
                                                value = customerLocationInput,
                                                onValueChange = { customerLocationInput = it },
                                                singleLine = true,
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (isPhoneInvalid) {
                                Text(
                                    text = if (isTamil) "10 இலக்க எண்ணை உள்ளிடவும் (எ.கா: 9876543210)" else "Enter a valid 10-digit number (e.g. 9876543210)",
                                    color = Color.Red,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Work Duration card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isTamil) "வேலை நேரம் கணக்கீடு" else "Duration & Timings", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                                // Mode switcher link
                                Text(
                                    text = if (isDirectDurationMode) (if (isTamil) "கடிகார நேரம்" else "Use Clock Time") else (if (isTamil) "நேரடி மணிநேரம்" else "Use Direct Duration"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E4D2B),
                                    modifier = Modifier.clickable { isDirectDurationMode = !isDirectDurationMode }
                                )
                            }

                            if (isDirectDurationMode) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Hours input
                                    Card(
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Hours", fontSize = 8.sp, color = Color.Gray)
                                                TextField(
                                                    value = manualHoursInput,
                                                    onValueChange = { manualHoursInput = it.filter { c -> c.isDigit() } },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = TextFieldDefaults.colors(
                                                        focusedContainerColor = Color.Transparent,
                                                        unfocusedContainerColor = Color.Transparent,
                                                        focusedIndicatorColor = Color.Transparent,
                                                        unfocusedIndicatorColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.fillMaxWidth().height(34.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Minutes input
                                    Card(
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Minutes", fontSize = 8.sp, color = Color.Gray)
                                                TextField(
                                                    value = manualMinutesInput,
                                                    onValueChange = { manualMinutesInput = it.filter { c -> c.isDigit() } },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = TextFieldDefaults.colors(
                                                        focusedContainerColor = Color.Transparent,
                                                        unfocusedContainerColor = Color.Transparent,
                                                        focusedIndicatorColor = Color.Transparent,
                                                        unfocusedIndicatorColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.fillMaxWidth().height(34.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Start time picker trigger
                                    Card(
                                        modifier = Modifier.weight(1f).height(52.dp).clickable {
                                            TimePickerDialog(context, { _, h, m ->
                                                startHour = h
                                                startMinute = m
                                            }, startHour, startMinute, false).show()
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("Start Time*", fontSize = 8.sp, color = Color.Gray)
                                                Text(String.format(Locale.US, "%02d:%02d %s", if (startHour % 12 == 0) 12 else startHour % 12, startMinute, if (startHour >= 12) "PM" else "AM"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    // End time picker trigger
                                    Card(
                                        modifier = Modifier.weight(1f).height(52.dp).clickable {
                                            TimePickerDialog(context, { _, h, m ->
                                                endHour = h
                                                endMinute = m
                                            }, endHour, endMinute, false).show()
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                                            Column {
                                                Text("End Time*", fontSize = 8.sp, color = Color.Gray)
                                                Text(String.format(Locale.US, "%02d:%02d %s", if (endHour % 12 == 0) 12 else endHour % 12, endMinute, if (endHour >= 12) "PM" else "AM"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Rate & Billing details Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (isTamil) "கட்டண விவரங்கள்" else "Rate & Billing Summary", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Hourly Rate Card
                                Card(
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("₹", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Hourly Rate*", fontSize = 8.sp, color = Color.Gray)
                                            TextField(
                                                value = hourlyRateInput,
                                                onValueChange = {
                                                    hourlyRateInput = it
                                                    if (hourlyRateError && (it.toDoubleOrNull() ?: 0.0) > 0.0) {
                                                        hourlyRateError = false
                                                    }
                                                },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            )
                                        }
                                    }
                                }

                                // Extra charges Card
                                Card(
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("₹", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Extra Charges", fontSize = 8.sp, color = Color.Gray)
                                            TextField(
                                                value = extraChargesInput,
                                                onValueChange = { extraChargesInput = it },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Amount received Card
                                Card(
                                    modifier = Modifier.weight(1.2f).height(52.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("₹", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Amount Received*", fontSize = 8.sp, color = Color.Gray)
                                            TextField(
                                                value = amountReceivedInput,
                                                onValueChange = { amountReceivedInput = it },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    focusedIndicatorColor = Color.Transparent,
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth().height(34.dp)
                                            )
                                        }
                                    }
                                }

                                // Total summary metrics
                                Column(
                                    modifier = Modifier.weight(0.8f).padding(horizontal = 4.dp),
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text("Calculated Bill", fontSize = 9.sp, color = Color.Gray)
                                    Text(formatInr(finalTotalAmount, settings.currency), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                }
                            }
                        }
                    }
                }

                // 5. Linked Expense Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isTamil) "இணைக்கப்பட்ட டீசல் செலவு" else "Linked Diesel Expense?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Switch(
                                    checked = includeLinkedExpense,
                                    onCheckedChange = { includeLinkedExpense = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF1E4D2B), checkedTrackColor = Color(0xFFE2EFE0))
                                )
                            }

                            if (includeLinkedExpense) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Expense Amount
                                    Card(
                                        modifier = Modifier.weight(1f).height(52.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text("₹", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Expense Amt*", fontSize = 8.sp, color = Color.Red)
                                                TextField(
                                                    value = linkedExpenseAmountInput,
                                                    onValueChange = { linkedExpenseAmountInput = it },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = TextFieldDefaults.colors(
                                                        focusedContainerColor = Color.Transparent,
                                                        unfocusedContainerColor = Color.Transparent,
                                                        focusedIndicatorColor = Color.Transparent,
                                                        unfocusedIndicatorColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.fillMaxWidth().height(34.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Expense Description
                                    Card(
                                        modifier = Modifier.weight(1.2f).height(52.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                        border = CardDefaults.outlinedCardBorder()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Expense Description", fontSize = 8.sp, color = Color.Red)
                                                TextField(
                                                    value = linkedExpenseDescriptionInput,
                                                    onValueChange = { linkedExpenseDescriptionInput = it },
                                                    singleLine = true,
                                                    colors = TextFieldDefaults.colors(
                                                        focusedContainerColor = Color.Transparent,
                                                        unfocusedContainerColor = Color.Transparent,
                                                        focusedIndicatorColor = Color.Transparent,
                                                        unfocusedIndicatorColor = Color.Transparent
                                                    ),
                                                    modifier = Modifier.fillMaxWidth().height(34.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. Review & Save button
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            var hasError = false
                            if (customerNameInput.isBlank()) {
                                customerNameError = true
                                hasError = true
                            }
                            if (hourlyRate <= 0.0) {
                                hourlyRateError = true
                                hasError = true
                            }
                            val isPhoneInvalid = customerPhoneInput.isNotBlank() && !isValid10DigitPhoneNumber(customerPhoneInput)
                            if (isPhoneInvalid) {
                                hasError = true
                            }

                            if (!hasError) {
                                isReviewScreenVisible = true
                            } else {
                                Toast.makeText(context, "Please correct the errors in the form", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isTamil) "சரிபார்த்து சேமிக்கவும்" else "Review & Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

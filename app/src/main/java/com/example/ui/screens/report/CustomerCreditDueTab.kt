package com.example.ui.screens.report

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.CustomerEntity
import com.example.data.entity.JobEntryEntity
import com.example.pdf.PdfGeneratorHelper
import com.example.ui.components.formatDate
import com.example.ui.components.formatInr
import com.example.ui.components.openDialer
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.*
import com.example.ui.util.Localization
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerCreditDueTab(
    settings: AppSettingsEntity,
    customers: List<CustomerEntity>,
    jobs: List<JobEntryEntity>,
    onRecordPayment: (customerId: Long, amount: Double, paymentMethod: String, dateMillis: Long, notes: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCustomerForDetails by remember { mutableStateOf<CustomerEntity?>(null) }
    var customerToPay by remember { mutableStateOf<CustomerEntity?>(null) }
    var sortAscending by remember { mutableStateOf(false) } // false = High to Low (default)

    val filteredCustomers = customers.filter { c ->
        (searchQuery.isBlank() || c.name.contains(searchQuery, ignoreCase = true) || c.phone.contains(searchQuery)) &&
                c.balanceDue > 0
    }.let { list ->
        if (sortAscending) list.sortedBy { it.balanceDue }
        else list.sortedByDescending { it.balanceDue }
    }

    val totalOutstanding = filteredCustomers.sumOf { it.balanceDue }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        // --- Custom Header ---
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
                        text = if (isTamil) "வாடிக்கையாளர் நிலுவை" else "Customer Credit Due",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Sort toggle button
                    IconButton(
                        onClick = { sortAscending = !sortAscending }
                    ) {
                        Icon(
                            imageVector = if (sortAscending) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (sortAscending) "Sort High to Low" else "Sort Low to High",
                            tint = Color(0xFF1E4D2B)
                        )
                    }
                    // PDF export
                    IconButton(
                        onClick = {
                            val file = PdfGeneratorHelper.generateBulkCustomerDuesPdf(
                                context = context,
                                settings = settings,
                                customers = customers
                            )
                            file?.let {
                                PdfGeneratorHelper.sharePdf(context, it, "Customer Credit Dues Report - ${settings.businessName}")
                            }
                        }
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Bulk PDF", tint = Color.Black)
                    }
                }
            }
        }

        // Sort indicator chip
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            color = Color.Transparent
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE2EFE0),
                    modifier = Modifier.clickable { sortAscending = !sortAscending }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (sortAscending) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (sortAscending) {
                                if (isTamil) "குறைவிலிருந்து அதிகம்" else "Low to High"
                            } else {
                                if (isTamil) "அதிகத்திலிருந்து குறைவு" else "High to Low"
                            },
                            fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E4D2B)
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
            // Outstanding Dues card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(65.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFFFCDD2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                        }
                        Column {
                            Text(if (isTamil) "மொத்த நிலுவைத் தொகை" else "Total Outstanding Dues", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                            Text(formatInr(totalOutstanding, settings.currency), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                }
            }

            // Search bar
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
                            placeholder = { Text(if (isTamil) "வாடிக்கையாளர் தேடவும்..." else "Search customer, location...", fontSize = 13.sp, color = Color.Gray) },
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

            // Dues list
            if (filteredCustomers.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Text(if (isTamil) "நிலுவை உள்ளவர்கள் யாரும் இல்லை! 🎉" else "All customer balances cleared! 🎉", color = Color.Gray)
                    }
                }
            } else {
                items(filteredCustomers, key = { it.id }) { customer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedCustomerForDetails = customer }
                            .padding(vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFEBEE)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = customer.name.take(1).uppercase(),
                                            color = Color(0xFFC62828),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }

                                    Column {
                                        Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                                        Text(
                                            text = "${customer.location} • ${customer.phone}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatInr(customer.balanceDue, settings.currency),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFFC62828)
                                    )
                                    Text(
                                        text = "${if (isTamil) "மொத்தம்" else "Billed"}: ${formatInr(customer.totalBilled, settings.currency)}",
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { customerToPay = customer },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isTamil) "+ தொகை வரவு" else "+ Record Payment",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Customer Statement Sheet redone in Dialog style
    selectedCustomerForDetails?.let { customer ->
        val customerJobs = jobs.filter {
            it.customerId == customer.id || it.customerName.equals(customer.name, ignoreCase = true)
        }

        Dialog(
            onDismissRequest = { selectedCustomerForDetails = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFF5F5F5)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = Color(0xFF1E4D2B), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { selectedCustomerForDetails = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Customer Statement", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            Row(
                                modifier = Modifier.clickable {
                                    val file = PdfGeneratorHelper.generateCustomerStatementPdf(
                                        context = context,
                                        settings = settings,
                                        customer = customer,
                                        jobs = customerJobs
                                    )
                                    file?.let { PdfGeneratorHelper.sharePdf(context, it, "Statement - ${customer.name}") }
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFFFFEBEE)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(customer.name.take(1).uppercase(), color = Color(0xFFC62828), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(customer.location.ifBlank { "No Location" } + " • " + customer.phone, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }

                                Text(
                                    text = formatInr(customer.balanceDue, settings.currency),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }

                        // Summary
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Work Billed", fontSize = 12.sp, color = Color.Gray)
                                    Text(formatInr(customer.totalBilled, settings.currency), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Amount Paid", fontSize = 12.sp, color = Color.Gray)
                                    Text(formatInr(customer.totalPaid, settings.currency), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Remaining Due Balance", fontSize = 12.sp, color = Color.Gray)
                                    Text(formatInr(customer.balanceDue, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                }
                            }
                        }

                        // Dial & Share Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (customer.phone.isNotBlank()) {
                                        openDialer(context, customer.phone)
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call Customer")
                            }

                            Button(
                                onClick = {
                                    val msg = "Namaste ${customer.name}, your outstanding tractor work due balance is ${formatInr(customer.balanceDue, settings.currency)} from ${settings.businessName}."
                                    openWhatsApp(context, customer.phone, msg)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("WhatsApp Due", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // Record payment dialog in Dialog style
    if (customerToPay != null) {
        val customer = customerToPay!!
        Dialog(
            onDismissRequest = { customerToPay = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var amountText by remember { mutableStateOf(customer.balanceDue.toInt().toString()) }
            var paymentMethod by remember { mutableStateOf("Cash") }
            var noteText by remember { mutableStateOf("") }
            var methodExpanded by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFF5F5F5)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = Color(0xFF1E4D2B), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { customerToPay = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Record Payment", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            Row(
                                modifier = Modifier.clickable {
                                    val amt = amountText.toDoubleOrNull() ?: 0.0
                                    if (amt > 0) {
                                        onRecordPayment(customer.id, amt, paymentMethod, System.currentTimeMillis(), noteText)
                                        customerToPay = null
                                    }
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Customer name display
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Recording payment for:", fontSize = 10.sp, color = Color.Gray)
                                Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Pending Dues: ${formatInr(customer.balanceDue, settings.currency)}", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Amount Card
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
                                    Text("Amount Received*", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = amountText,
                                        onValueChange = { amountText = it },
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

                        // Payment mode
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { methodExpanded = true },
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF1E4D2B))
                                        Column {
                                            Text("Payment Method*", fontSize = 9.sp, color = Color.Gray)
                                            Text(paymentMethod, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(expanded = methodExpanded, onDismissRequest = { methodExpanded = false }) {
                                listOf("Cash", "GPay", "UPI", "Bank Transfer", "Cheque").forEach { m ->
                                    DropdownMenuItem(text = { Text(m) }, onClick = { paymentMethod = m; methodExpanded = false })
                                }
                            }
                        }

                        // Note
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
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF1E4D2B))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Payment Note (Optional)", fontSize = 9.sp, color = Color.Gray)
                                    TextField(
                                        value = noteText,
                                        onValueChange = { noteText = it },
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
                    }
                }
            }
        }
    }
}

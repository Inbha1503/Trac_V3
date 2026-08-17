package com.example.ui.screens.report

import android.app.DatePickerDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.WithdrawalEntity
import com.example.pdf.PdfGeneratorHelper
import com.example.ui.components.ChartPalette
import com.example.ui.components.PartnerWithdrawalPieChart
import com.example.ui.components.PieChartSlice
import com.example.ui.components.formatDateTime
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.ui.util.Localization

val WithdrawalCategories = listOf(
    "Personal Use",
    "Fuel Advance",
    "Salary",
    "Profit Share",
    "Emergency",
    "Maintenance Advance",
    "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawalTab(
    settings: AppSettingsEntity,
    withdrawals: List<WithdrawalEntity>,
    partners: List<PartnerEntity>,
    availableAmount: Double,
    totalWithdrawn: Double,
    onAddWithdrawal: (WithdrawalEntity) -> Unit,
    onDeleteWithdrawal: (WithdrawalEntity) -> Unit,
    onBack: () -> Unit
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)
    val context = LocalContext.current
    var showTakeAmountDialog by remember { mutableStateOf(false) }
    var selectedPartnerFilter by remember { mutableStateOf("All") }
    var partnerDropdownExpanded by remember { mutableStateOf(false) }
    var withdrawalToDelete by remember { mutableStateOf<WithdrawalEntity?>(null) }

    val filteredWithdrawals = withdrawals.filter {
        selectedPartnerFilter == "All" || it.partnerName.contains(selectedPartnerFilter, ignoreCase = true)
    }

    val currentFilteredTotal = filteredWithdrawals.sumOf { it.amount }

    // Dynamic Slices for Pie Chart
    val pieSlices = remember(filteredWithdrawals, partners, selectedPartnerFilter) {
        val targetPartners = if (selectedPartnerFilter == "All") {
            partners
        } else {
            partners.filter { it.name.contains(selectedPartnerFilter, ignoreCase = true) }
        }

        targetPartners.mapIndexed { index, partner ->
            val pWithdrawals = filteredWithdrawals.filter { it.partnerName.contains(partner.name, ignoreCase = true) }
            val amount = pWithdrawals.sumOf { it.amount }
            val count = pWithdrawals.size
            val color = ChartPalette.getOrElse(index) { ChartPalette[0] }
            PieChartSlice(
                name = partner.name,
                value = amount,
                color = color,
                subText = if (isTamil) "$count பரிவர்த்தனைகள்" else "$count txns"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        // --- Header ---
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
                        text = if (isTamil) "பங்குதாரர் பணம்" else "Withdrawals",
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
                            val file = PdfGeneratorHelper.generateWithdrawalReportPdf(
                                context = context,
                                settings = settings,
                                availableAmount = availableAmount,
                                totalWithdrawn = totalWithdrawn,
                                withdrawals = filteredWithdrawals
                            )
                            file?.let {
                                PdfGeneratorHelper.sharePdf(context, it, "Withdrawals - ${settings.businessName}")
                            }
                        }
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = Color.Black)
                    }

                    Button(
                        onClick = { showTakeAmountDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E4D2B)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isTamil) "எடுப்பு" else "Drawings",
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
            // --- Metrics summary ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Available Balance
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
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(if (isTamil) "ரொக்க இருப்பு" else "Cash Balance", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text(formatInr(availableAmount, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    // Total drawings
                    Card(
                        modifier = Modifier.weight(1f).height(65.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFFFFF59D)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, tint = Color(0xFFF57F17), modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(if (isTamil) "பங்கு எடுப்பு" else "Total Drawn", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text(formatInr(totalWithdrawn, settings.currency), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            // --- Partner filter chip ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Filter Partner:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White)
                                .border(CardDefaults.outlinedCardBorder(), RoundedCornerShape(6.dp))
                                .clickable { partnerDropdownExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(selectedPartnerFilter, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }

                        DropdownMenu(
                            expanded = partnerDropdownExpanded,
                            onDismissRequest = { partnerDropdownExpanded = false }
                        ) {
                            DropdownMenuItem(text = { Text("All") }, onClick = { selectedPartnerFilter = "All"; partnerDropdownExpanded = false })
                            partners.forEach { partner ->
                                DropdownMenuItem(text = { Text(partner.name) }, onClick = { selectedPartnerFilter = partner.name; partnerDropdownExpanded = false })
                            }
                        }
                    }
                }
            }

            // Pie Chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        PartnerWithdrawalPieChart(
                            slices = pieSlices,
                            totalAmount = currentFilteredTotal
                        )
                    }
                }
            }

            // Breakdown
            item {
                Text(
                    text = "Past Drawings Ledger",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            if (filteredWithdrawals.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        Text("No drawings recorded", color = Color.Gray)
                    }
                }
            } else {
                items(filteredWithdrawals, key = { it.id }) { w ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF9C4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFFF57F17), modifier = Modifier.size(18.dp))
                                }

                                Column {
                                    Text(w.partnerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(w.category + " • " + w.note, fontSize = 11.sp, color = Color.Gray)
                                    Text(formatDateTime(w.timestamp), fontSize = 9.sp, color = Color.Gray)
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(formatInr(w.amount, settings.currency), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFF57F17))
                                IconButton(onClick = { withdrawalToDelete = w }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Take Amount dialog redesigned
    if (showTakeAmountDialog) {
        Dialog(
            onDismissRequest = { showTakeAmountDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var selectedPartner by remember { mutableStateOf(partners.firstOrNull()?.name ?: "Muthu") }
            var amountText by remember { mutableStateOf("") }
            var selectedCategory by remember { mutableStateOf("Personal Use") }
            var noteText by remember { mutableStateOf("") }

            var partnerExpanded by remember { mutableStateOf(false) }
            var categoryExpanded by remember { mutableStateOf(false) }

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
                                IconButton(onClick = { showTakeAmountDialog = false }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Record Withdrawal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            Row(
                                modifier = Modifier.clickable {
                                    val amt = amountText.toDoubleOrNull() ?: 0.0
                                    if (amt > 0) {
                                        val p = partners.find { it.name == selectedPartner }
                                        onAddWithdrawal(
                                            WithdrawalEntity(
                                                partnerId = p?.id ?: 0L,
                                                partnerName = selectedPartner,
                                                amount = amt,
                                                category = selectedCategory,
                                                note = noteText,
                                                timestamp = System.currentTimeMillis()
                                            )
                                        )
                                        showTakeAmountDialog = false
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
                        // Partner
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { partnerExpanded = true },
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
                                        Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E4D2B))
                                        Column {
                                            Text("Partner Name*", fontSize = 9.sp, color = Color.Gray)
                                            Text(selectedPartner, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(expanded = partnerExpanded, onDismissRequest = { partnerExpanded = false }) {
                                partners.forEach { p ->
                                    DropdownMenuItem(text = { Text(p.name) }, onClick = { selectedPartner = p.name; partnerExpanded = false })
                                }
                            }
                        }

                        // Amount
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
                                    Text("Withdrawal Amount*", fontSize = 9.sp, color = Color.Gray)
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

                        // Category
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(54.dp).clickable { categoryExpanded = true },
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
                                            Text("Category / Purpose*", fontSize = 9.sp, color = Color.Gray)
                                            Text(selectedCategory, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                                WithdrawalCategories.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { selectedCategory = cat; categoryExpanded = false })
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
                                    Text("Note (Optional)", fontSize = 9.sp, color = Color.Gray)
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

    // Delete confirm dialog
    withdrawalToDelete?.let { w ->
        AlertDialog(
            onDismissRequest = { withdrawalToDelete = null },
            title = { Text("Delete drawing log?") },
            text = { Text("Confirm deletion of ${formatInr(w.amount)} taken by ${w.partnerName}.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWithdrawal(w)
                        withdrawalToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { withdrawalToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

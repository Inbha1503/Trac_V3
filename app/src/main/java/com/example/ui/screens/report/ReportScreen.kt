package com.example.ui.screens.report

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.CustomerEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.data.entity.WithdrawalEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.ui.viewmodel.ReportSubPage

@Composable
fun ReportScreen(
    currentSubPage: ReportSubPage,
    onSubPageSelected: (ReportSubPage) -> Unit,
    settings: AppSettingsEntity,
    expenses: List<ExpenseEntity>,
    jobs: List<JobEntryEntity>,
    customers: List<CustomerEntity>,
    withdrawals: List<WithdrawalEntity>,
    partners: List<PartnerEntity>,
    tractors: List<TractorEntity>,
    totalSales: Double,
    totalExpenses: Double,
    netBalance: Double,
    availableAmount: Double,
    totalWithdrawn: Double,
    onAddExpense: (ExpenseEntity) -> Unit,
    onUpdateExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddWithdrawal: (WithdrawalEntity) -> Unit,
    onDeleteWithdrawal: (WithdrawalEntity) -> Unit,
    onRecordPayment: (customerId: Long, amount: Double, paymentMethod: String, dateMillis: Long, notes: String) -> Unit = { _, _, _, _, _ -> }
) {
    val isTamil = settings.language.equals("TA", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        when (currentSubPage) {
            ReportSubPage.MENU -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Custom Header Bar for Report Menu
                    Surface(
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().shadow(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2EFE0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Assessment, contentDescription = null, tint = Color(0xFF1E4D2B), modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTamil) "வணிக அறிக்கைகள்" else "Reports & Analytics",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    ReportMenuDashboard(
                        isTamil = isTamil,
                        currency = settings.currency,
                        expensesCount = expenses.size,
                        totalExpenses = totalExpenses,
                        netBalance = netBalance,
                        totalWithdrawn = totalWithdrawn,
                        totalPendingDue = customers.filter { it.balanceDue > 0 }.sumOf { it.balanceDue },
                        pendingCustomersCount = customers.count { it.balanceDue > 0 },
                        totalSales = totalSales,
                        jobsCount = jobs.size,
                        onNavigate = onSubPageSelected
                    )
                }
            }
            ReportSubPage.EXPENSES -> {
                ExpensesTab(
                    settings = settings,
                    expenses = expenses,
                    tractors = tractors,
                    partners = partners,
                    onAddExpense = onAddExpense,
                    onUpdateExpense = onUpdateExpense,
                    onDeleteExpense = onDeleteExpense
                )
            }
            ReportSubPage.BALANCE_SHEET -> {
                BalanceSheetTab(
                    settings = settings,
                    jobs = jobs,
                    expenses = expenses,
                    totalSales = totalSales,
                    totalExpenses = totalExpenses,
                    netBalance = netBalance,
                    onBack = { onSubPageSelected(ReportSubPage.MENU) }
                )
            }
            ReportSubPage.WITHDRAWAL -> {
                WithdrawalTab(
                    settings = settings,
                    withdrawals = withdrawals,
                    partners = partners,
                    availableAmount = availableAmount,
                    totalWithdrawn = totalWithdrawn,
                    onAddWithdrawal = onAddWithdrawal,
                    onDeleteWithdrawal = onDeleteWithdrawal,
                    onBack = { onSubPageSelected(ReportSubPage.MENU) }
                )
            }
            ReportSubPage.CUSTOMER_CREDIT_DUE -> {
                CustomerCreditDueTab(
                    settings = settings,
                    customers = customers,
                    jobs = jobs,
                    onRecordPayment = onRecordPayment,
                    onBack = { onSubPageSelected(ReportSubPage.MENU) }
                )
            }
            ReportSubPage.DETAILS_REPORT -> {
                DetailsReportTab(
                    settings = settings,
                    jobs = jobs,
                    tractors = tractors,
                    partners = partners,
                    onBack = { onSubPageSelected(ReportSubPage.MENU) }
                )
            }
        }
    }
}

@Composable
fun ReportMenuDashboard(
    isTamil: Boolean,
    currency: String,
    expensesCount: Int,
    totalExpenses: Double,
    netBalance: Double,
    totalWithdrawn: Double,
    totalPendingDue: Double,
    pendingCustomersCount: Int,
    totalSales: Double,
    jobsCount: Int,
    onNavigate: (ReportSubPage) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Intro Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isTamil) "வணிக அறிக்கை பகுப்பாய்வு" else "Tractor Fleet Business Audit",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isTamil)
                            "செயல்திறன் பகுப்பாய்வு, பங்குதாரர் பங்கீடு, வாடிக்கையாளர் நிலுவைகள் மற்றும் PDF தாள்களைத் பதிவிறக்கவும்."
                        else
                            "Review detailed profit & loss analysis, partner withdrawal registers, and export printable PDF reports.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // 1. Details Report Card (Work Logs)
        item {
            ReportMenuCard(
                title = if (isTamil) "விவர அறிக்கை (வேலைகள்)" else "Details Report (Work Logs)",
                subtitle = if (isTamil) "டிராக்டர் வேலை நேரங்கள், ஓட்டுநர்கள் & கட்டணங்கள்" else "Tractor field hours, operators, work categories & receipts",
                icon = Icons.Default.List,
                iconBgColor = Color(0xFFE2EFE0),
                iconTint = Color(0xFF1E4D2B),
                statLabel = if (isTamil) "மொத்த வேலை தொகை" else "Total Work Billed",
                statValue = formatInr(totalSales, currency),
                badgeText = "$jobsCount Jobs",
                badgeBgColor = Color(0xFFE2EFE0),
                onClick = { onNavigate(ReportSubPage.DETAILS_REPORT) }
            )
        }

        // 2. Expenses Card
        item {
            ReportMenuCard(
                title = if (isTamil) "செலவுகள்" else "Fleet Expenses",
                subtitle = if (isTamil) "டீசல், பராமரிப்பு, பழுதுபார்ப்பு & ஓட்டுநர் படி" else "Diesel logs, repairs, punctures & driver batta",
                icon = Icons.Default.LocalGasStation,
                iconBgColor = Color(0xFFFFEBEE),
                iconTint = Color(0xFFC62828),
                statLabel = if (isTamil) "மொத்த செலவுகள்" else "Total Expenses",
                statValue = formatInr(totalExpenses, currency),
                badgeText = "$expensesCount Entries",
                badgeBgColor = Color(0xFFFFEBEE),
                onClick = { onNavigate(ReportSubPage.EXPENSES) }
            )
        }

        // 3. Balance Sheet Card
        item {
            ReportMenuCard(
                title = if (isTamil) "இருப்புநிலை விவரம்" else "P&L Balance Sheet",
                subtitle = if (isTamil) "வருவாய் vs செலவு மற்றும் நிகர வணிக லாபம்" else "Revenue vs. expenses, net profit statements & ledger",
                icon = Icons.Default.Assessment,
                iconBgColor = Color(0xFFFFF9C4),
                iconTint = Color(0xFFF57F17),
                statLabel = if (isTamil) "நிகர லாபம்" else "Net Business Profit",
                statValue = formatInr(netBalance, currency),
                badgeText = if (netBalance >= 0) "Profit" else "Loss",
                badgeBgColor = if (netBalance >= 0) Color(0xFFC8E6C9) else Color(0xFFFFCDD2),
                onClick = { onNavigate(ReportSubPage.BALANCE_SHEET) }
            )
        }

        // 4. Withdrawal Card
        item {
            ReportMenuCard(
                title = if (isTamil) "பங்குதாரர் பணம் எடுத்தல்" else "Partner Withdrawals",
                subtitle = if (isTamil) "சொந்த தேவை, முன்பணம் & பங்கு பகிர்வு விவரங்கள்" else "Partner split drawings, cash balance splits & split chart",
                icon = Icons.Default.AccountBalanceWallet,
                iconBgColor = Color(0xFFE0F7FA),
                iconTint = Color(0xFF006064),
                statLabel = if (isTamil) "மொத்தம் எடுக்கப்பட்டது" else "Total Withdrawn",
                statValue = formatInr(totalWithdrawn, currency),
                badgeText = "Drawings",
                badgeBgColor = Color(0xFFE0F7FA),
                onClick = { onNavigate(ReportSubPage.WITHDRAWAL) }
            )
        }

        // 5. Customer Credit Due Card
        item {
            ReportMenuCard(
                title = if (isTamil) "கடன் நிலுவைத் தொகை" else "Customer Credit Due",
                subtitle = if (isTamil) "வாடிக்கையாளர் நிலுவை மற்றும் வாட்ஸ்அப் ரசீதுகள்" else "Outstanding balance lists, customer ledgers & sharing",
                icon = Icons.Default.PendingActions,
                iconBgColor = Color(0xFFFFE0B2),
                iconTint = Color(0xFFE65100),
                statLabel = if (isTamil) "மொத்த நிலுவை" else "Total Outstanding",
                statValue = formatInr(totalPendingDue, currency),
                badgeText = "$pendingCustomersCount Dues",
                badgeBgColor = Color(0xFFFFE0B2),
                onClick = { onNavigate(ReportSubPage.CUSTOMER_CREDIT_DUE) }
            )
        }
    }
}

@Composable
fun ReportMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    statLabel: String,
    statValue: String,
    badgeText: String,
    badgeBgColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Surface(shape = RoundedCornerShape(6.dp), color = badgeBgColor) {
                            Text(text = badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = iconTint, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = subtitle, fontSize = 11.sp, color = Color.Gray, maxLines = 2, lineHeight = 15.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF9F9F9))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = statLabel, fontSize = 11.sp, color = Color.Gray)
                Text(text = statValue, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

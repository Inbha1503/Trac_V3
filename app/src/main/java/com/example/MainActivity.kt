package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AppTopHeader
import com.example.ui.screens.account.AccountScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.entry.NewEntryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.report.ReportScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AccountSubPage
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ReportSubPage

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel = viewModel, onShowToast = { msg ->
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                })
            }
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: MainViewModel,
    onShowToast: (String) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val partners by viewModel.partners.collectAsState()
    val tractors by viewModel.tractors.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val jobs by viewModel.jobs.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val withdrawals by viewModel.withdrawals.collectAsState()

    val totalReceived by viewModel.totalReceived.collectAsState()
    val totalPending by viewModel.totalPending.collectAsState()
    val totalExpenses by viewModel.totalExpenses.collectAsState()
    val totalWithdrawn by viewModel.totalWithdrawn.collectAsState()
    val availableAmount by viewModel.availableAmount.collectAsState()
    val netBalance by viewModel.netBalance.collectAsState()

    val currentTab by viewModel.currentTab.collectAsState()
    val currentReportSubPage by viewModel.currentReportSubPage.collectAsState()
    val currentAccountSubPage by viewModel.currentAccountSubPage.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    // Handle Hardware Back Button
    // Priority order matters: most-specific handlers first
    BackHandler(enabled = currentTab == BottomTab.REPORT && currentReportSubPage != ReportSubPage.MENU) {
        viewModel.setReportSubPage(ReportSubPage.MENU)
    }
    BackHandler(enabled = currentTab == BottomTab.ACCOUNT && currentAccountSubPage != AccountSubPage.MAIN) {
        viewModel.setAccountSubPage(AccountSubPage.MAIN)
    }
    // Only go back to HOME from REPORT/ACCOUNT main pages, NOT from NEW_ENTRY (let system handle)
    BackHandler(
        enabled = (currentTab == BottomTab.REPORT && currentReportSubPage == ReportSubPage.MENU) ||
                  (currentTab == BottomTab.ACCOUNT && currentAccountSubPage == AccountSubPage.MAIN)
    ) {
        viewModel.setBottomTab(BottomTab.HOME)
    }

    val isTamil = settings.language == "TA"

    val topBarTitle: String
    val showBackButton: Boolean
    val onBackAction: (() -> Unit)?

    when (currentTab) {
        BottomTab.HOME -> {
            topBarTitle = "AIDHUNT Trac"
            showBackButton = false
            onBackAction = null
        }
        BottomTab.NEW_ENTRY -> {
            topBarTitle = if (isTamil) "புதிய வேலை பதிவு" else "New Work Entry"
            showBackButton = false
            onBackAction = null
        }
        BottomTab.REPORT -> {
            when (currentReportSubPage) {
                ReportSubPage.MENU -> {
                    topBarTitle = if (isTamil) "அறிக்கைகள் & பகுப்பாய்வு" else "Reports & Analytics"
                    showBackButton = false
                    onBackAction = null
                }
                ReportSubPage.EXPENSES -> {
                    topBarTitle = if (isTamil) "டிராக்டர் செலவுகள்" else "Fleet Expenses"
                    showBackButton = true
                    onBackAction = { viewModel.setReportSubPage(ReportSubPage.MENU) }
                }
                ReportSubPage.BALANCE_SHEET -> {
                    topBarTitle = if (isTamil) "இருப்புநிலை அறிக்கை" else "Balance Sheet"
                    showBackButton = true
                    onBackAction = { viewModel.setReportSubPage(ReportSubPage.MENU) }
                }
                ReportSubPage.WITHDRAWAL -> {
                    topBarTitle = if (isTamil) "பங்குதாரர் எடுத்த தொகை" else "Partner Withdrawals"
                    showBackButton = true
                    onBackAction = { viewModel.setReportSubPage(ReportSubPage.MENU) }
                }
                ReportSubPage.CUSTOMER_CREDIT_DUE -> {
                    topBarTitle = if (isTamil) "வாடிக்கையாளர் கடன் நிலுவை" else "Customer Credit Due"
                    showBackButton = true
                    onBackAction = { viewModel.setReportSubPage(ReportSubPage.MENU) }
                }
                ReportSubPage.DETAILS_REPORT -> {
                    topBarTitle = if (isTamil) "விவர அறிக்கை" else "Details Report"
                    showBackButton = true
                    onBackAction = { viewModel.setReportSubPage(ReportSubPage.MENU) }
                }
            }
        }
        BottomTab.ACCOUNT -> {
            when (currentAccountSubPage) {
                AccountSubPage.MAIN -> {
                    topBarTitle = if (isTamil) "கணக்கு & அமைப்புகள்" else "Account & Fleet"
                    showBackButton = false
                    onBackAction = null
                }
                AccountSubPage.MANAGE_TRACTORS -> {
                    topBarTitle = if (isTamil) "டிராக்டர்களை நிர்வகி" else "Manage Fleet Tractors"
                    showBackButton = true
                    onBackAction = { viewModel.setAccountSubPage(AccountSubPage.MAIN) }
                }
                AccountSubPage.MANAGE_PARTNERS -> {
                    topBarTitle = if (isTamil) "பங்குதாரர்களை நிர்வகி" else "Manage Partners"
                    showBackButton = true
                    onBackAction = { viewModel.setAccountSubPage(AccountSubPage.MAIN) }
                }
                AccountSubPage.SETTINGS -> {
                    topBarTitle = if (isTamil) "வணிக விருப்பத்தேர்வுகள்" else "Business Preferences"
                    showBackButton = true
                    onBackAction = { viewModel.setAccountSubPage(AccountSubPage.MAIN) }
                }
                AccountSubPage.EDIT_PROFILE -> {
                    topBarTitle = if (isTamil) "சுயவிவரத்தை திருத்து" else "Edit Partner Profile"
                    showBackButton = true
                    onBackAction = { viewModel.setAccountSubPage(AccountSubPage.MAIN) }
                }
            }
        }
    }

    if (!settings.isLoggedIn) {
        LoginScreen(
            onLoginSuccess = { phone, otp ->
                viewModel.loginWithOtp(phone, otp) {
                    onShowToast(if (isTamil) "பகிர்ந்த கணக்கில் இணைக்கப்பட்டது" else "Logged in to Shared Account")
                }
            },
            isLoggingIn = isSyncing
        )
    } else {
        Scaffold(
            topBar = {},
            bottomBar = {
                AppBottomNav(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.setBottomTab(it) },
                    isTamil = isTamil
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        BottomTab.HOME -> {
                            HomeScreen(
                                settings = settings,
                                totalReceived = totalReceived,
                                totalPending = totalPending,
                                availableBalance = availableAmount,
                                recentJobs = jobs,
                                partners = partners,
                                isSyncing = isSyncing,
                                onSyncClick = {
                                    viewModel.triggerSync()
                                    onShowToast(if (isTamil) "அனைத்து 3 சாதனங்களுக்கும் ஒத்திசைக்கப்பட்டது" else "Synced across all 3 partner devices")
                                },
                                onPartnerSelected = { partner ->
                                    viewModel.setActivePartner(partner)
                                    onShowToast(if (isTamil) "${partner.name} -க்கு மாற்றப்பட்டது" else "Switched to ${partner.name}")
                                },
                                onFabClick = { viewModel.setBottomTab(BottomTab.NEW_ENTRY) },
                                onDeleteJob = { job ->
                                    viewModel.deleteJob(job)
                                    onShowToast("Job entry deleted")
                                }
                            )
                        }

                        BottomTab.REPORT -> {
                            ReportScreen(
                                currentSubPage = currentReportSubPage,
                                onSubPageSelected = { viewModel.setReportSubPage(it) },
                                settings = settings,
                                expenses = expenses,
                                jobs = jobs,
                                customers = customers,
                                withdrawals = withdrawals,
                                partners = partners,
                                tractors = tractors,
                                totalSales = totalReceived,
                                totalExpenses = totalExpenses,
                                netBalance = netBalance,
                                availableAmount = availableAmount,
                                totalWithdrawn = totalWithdrawn,
                                onAddExpense = { expense ->
                                    viewModel.addExpense(expense) {
                                        onShowToast("Expense added")
                                    }
                                },
                                onUpdateExpense = { expense ->
                                    viewModel.updateExpense(expense) {
                                        onShowToast("Expense updated")
                                    }
                                },
                                onDeleteExpense = { expense ->
                                    viewModel.deleteExpense(expense)
                                    onShowToast("Expense deleted")
                                },
                                onAddWithdrawal = { withdrawal ->
                                    viewModel.addWithdrawal(withdrawal) {
                                        onShowToast("Withdrawal recorded")
                                    }
                                },
                                onDeleteWithdrawal = { withdrawal ->
                                    viewModel.deleteWithdrawal(withdrawal)
                                    onShowToast("Withdrawal deleted")
                                },
                                onRecordPayment = { customerId, amount, method, dateMillis, notes ->
                                    viewModel.recordCustomerPayment(
                                        customerId = customerId,
                                        amount = amount,
                                        paymentMethod = method,
                                        dateMillis = dateMillis,
                                        notes = notes,
                                        addedByPartner = settings.activePartnerName
                                    ) {
                                        onShowToast("Payment recorded successfully")
                                    }
                                }
                            )
                        }

                        BottomTab.NEW_ENTRY -> {
                            NewEntryScreen(
                                settings = settings,
                                tractors = tractors,
                                customers = customers,
                                onSaveJob = { job, linkedExpense, onReset ->
                                    viewModel.saveJobEntry(job, linkedExpense) {
                                        onReset()
                                        onShowToast("Job Entry saved successfully!")
                                        viewModel.setBottomTab(BottomTab.HOME)
                                    }
                                },
                                onUpdateLockedTractor = { locked ->
                                    viewModel.updateSettings(settings.copy(lockedTractorLabel = locked))
                                }
                            )
                        }

                        BottomTab.ACCOUNT -> {
                            AccountScreen(
                                currentSubPage = currentAccountSubPage,
                                onSubPageSelected = { viewModel.setAccountSubPage(it) },
                                settings = settings,
                                partners = partners,
                                tractors = tractors,
                                isSyncing = isSyncing,
                                onTriggerSync = {
                                    viewModel.triggerSync()
                                    onShowToast("Cloud Sync Complete")
                                },
                                onAddTractor = {
                                    viewModel.addTractor(it) { onShowToast("Tractor added") }
                                },
                                onUpdateTractor = {
                                    viewModel.updateTractor(it) { onShowToast("Tractor updated") }
                                },
                                onDeleteTractor = {
                                    viewModel.deleteTractor(it)
                                    onShowToast("Tractor deleted")
                                },
                                onAddPartner = {
                                    viewModel.addPartner(it) { onShowToast("Partner added") }
                                },
                                onUpdatePartner = {
                                    viewModel.updatePartner(it) { onShowToast("Partner updated") }
                                },
                                onDeletePartner = {
                                    viewModel.deletePartner(it)
                                    onShowToast("Partner removed")
                                },
                                onUpdateSettings = {
                                    viewModel.updateSettings(it) { onShowToast("Settings updated") }
                                },
                                onLogout = {
                                    viewModel.logout { onShowToast("Logged out") }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

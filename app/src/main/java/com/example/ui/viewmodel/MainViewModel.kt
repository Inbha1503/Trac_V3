package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.CustomerEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.data.entity.WithdrawalEntity
import com.example.data.repository.TractorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BottomTab {
    HOME,
    REPORT,
    NEW_ENTRY,
    ACCOUNT
}

enum class ReportSubPage {
    MENU,
    EXPENSES,
    BALANCE_SHEET,
    WITHDRAWAL,
    CUSTOMER_CREDIT_DUE,
    DETAILS_REPORT
}

enum class AccountSubPage {
    MAIN,
    MANAGE_TRACTORS,
    MANAGE_PARTNERS,
    SETTINGS,
    EDIT_PROFILE
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TractorRepository

    init {
        val database = AppDatabase.getInstance(application)
        repository = TractorRepository(database)
    }

    // App Navigation & Tab State
    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab.asStateFlow()

    private val _currentReportSubPage = MutableStateFlow(ReportSubPage.MENU)
    val currentReportSubPage: StateFlow<ReportSubPage> = _currentReportSubPage.asStateFlow()

    private val _currentAccountSubPage = MutableStateFlow(AccountSubPage.MAIN)
    val currentAccountSubPage: StateFlow<AccountSubPage> = _currentAccountSubPage.asStateFlow()

    fun setBottomTab(tab: BottomTab) {
        _currentTab.value = tab
        _currentReportSubPage.value = ReportSubPage.MENU
        _currentAccountSubPage.value = AccountSubPage.MAIN
    }

    fun setReportSubPage(subPage: ReportSubPage) {
        _currentReportSubPage.value = subPage
    }

    fun setAccountSubPage(subPage: AccountSubPage) {
        _currentAccountSubPage.value = subPage
    }

    // Sync State
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow("All partner data in sync with Cloud (Offline Ready)")
    val syncMessage: StateFlow<String> = _syncMessage.asStateFlow()

    // 1. Settings & Profile
    val settings: StateFlow<AppSettingsEntity> = repository.settingsFlow
        .combine(MutableStateFlow(Unit)) { set, _ -> set ?: AppSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    // 2. Partners
    val partners: StateFlow<List<PartnerEntity>> = repository.allPartners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Tractors
    val tractors: StateFlow<List<TractorEntity>> = repository.allTractors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 4. Customers
    val customers: StateFlow<List<CustomerEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customersWithDue: StateFlow<List<CustomerEntity>> = repository.customersWithDue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 5. Jobs
    val jobs: StateFlow<List<JobEntryEntity>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 6. Expenses
    val expenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 7. Withdrawals
    val withdrawals: StateFlow<List<WithdrawalEntity>> = repository.allWithdrawals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Aggregates & Financial calculations
    val totalReceived: StateFlow<Double> = repository.totalReceived
        .combine(MutableStateFlow(Unit)) { total, _ -> total ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPending: StateFlow<Double> = repository.totalPending
        .combine(MutableStateFlow(Unit)) { total, _ -> total ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = repository.totalExpenses
        .combine(MutableStateFlow(Unit)) { total, _ -> total ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalWithdrawn: StateFlow<Double> = repository.totalWithdrawn
        .combine(MutableStateFlow(Unit)) { total, _ -> total ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Available Amount = Total Received - Total Expenses - Total Withdrawn
    val availableAmount: StateFlow<Double> = combine(
        totalReceived,
        totalExpenses,
        totalWithdrawn
    ) { rec, exp, wth ->
        rec - exp - wth
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Net Balance = Total Received - Total Expenses
    val netBalance: StateFlow<Double> = combine(
        totalReceived,
        totalExpenses
    ) { rec, exp ->
        rec - exp
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // --- Actions ---

    fun saveJobEntry(
        job: JobEntryEntity,
        linkedExpense: ExpenseEntity? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveJobEntry(job, linkedExpense)
            triggerSync()
            onSuccess()
        }
    }

    fun recordCustomerPayment(
        customerId: Long,
        amount: Double,
        paymentMethod: String,
        dateMillis: Long,
        notes: String,
        addedByPartner: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.recordCustomerPayment(
                customerId = customerId,
                amount = amount,
                paymentMethod = paymentMethod,
                dateMillis = dateMillis,
                notes = notes,
                addedByPartner = addedByPartner
            )
            triggerSync()
            onSuccess()
        }
    }

    fun deleteJob(job: JobEntryEntity) {
        viewModelScope.launch {
            repository.deleteJob(job)
            triggerSync()
        }
    }

    fun addExpense(expense: ExpenseEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addExpense(expense)
            triggerSync()
            onSuccess()
        }
    }

    fun updateExpense(expense: ExpenseEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateExpense(expense)
            triggerSync()
            onSuccess()
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            triggerSync()
        }
    }

    fun addWithdrawal(withdrawal: WithdrawalEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addWithdrawal(withdrawal)
            triggerSync()
            onSuccess()
        }
    }

    fun deleteWithdrawal(withdrawal: WithdrawalEntity) {
        viewModelScope.launch {
            repository.deleteWithdrawal(withdrawal)
            triggerSync()
        }
    }

    fun addTractor(tractor: TractorEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addTractor(tractor)
            triggerSync()
            onSuccess()
        }
    }

    fun updateTractor(tractor: TractorEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateTractor(tractor)
            triggerSync()
            onSuccess()
        }
    }

    fun deleteTractor(tractor: TractorEntity) {
        viewModelScope.launch {
            repository.deleteTractor(tractor)
            triggerSync()
        }
    }

    fun addPartner(partner: PartnerEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addPartner(partner)
            triggerSync()
            onSuccess()
        }
    }

    fun updatePartner(partner: PartnerEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updatePartner(partner)
            triggerSync()
            onSuccess()
        }
    }

    fun deletePartner(partner: PartnerEntity) {
        viewModelScope.launch {
            repository.deletePartner(partner)
            triggerSync()
        }
    }

    fun setActivePartner(partner: PartnerEntity) {
        viewModelScope.launch {
            repository.setActivePartner(
                partnerName = "${partner.name} (${partner.role})",
                partnerPhone = partner.phone
            )
            triggerSync()
        }
    }

    fun updateSettings(updated: AppSettingsEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateSettings(updated)
            triggerSync()
            onSuccess()
        }
    }

    fun triggerSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = "Syncing with cloud & partner devices..."
            delay(900) // Realistic smooth sync animation
            repository.triggerSync()
            _isSyncing.value = false
            _syncMessage.value = "All partner data in sync with Cloud"
        }
    }

    fun getJobsForCustomer(customerId: Long) = repository.getJobsForCustomer(customerId)

    fun loginWithOtp(phone: String, otp: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isSyncing.value = true
            delay(800)
            val current = settings.value
            repository.updateSettings(
                current.copy(
                    isLoggedIn = true,
                    activePartnerPhone = phone
                )
            )
            _isSyncing.value = false
            onComplete()
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(current.copy(isLoggedIn = false))
            onComplete()
        }
    }
}

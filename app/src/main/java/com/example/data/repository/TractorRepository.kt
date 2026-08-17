package com.example.data.repository

import com.example.data.database.AppDatabase
import com.example.data.entity.AppSettingsEntity
import com.example.data.entity.CustomerEntity
import com.example.data.entity.ExpenseEntity
import com.example.data.entity.JobEntryEntity
import com.example.data.entity.PartnerEntity
import com.example.data.entity.TractorEntity
import com.example.data.entity.WithdrawalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TractorRepository(private val database: AppDatabase) {

    private val partnerDao = database.partnerDao()
    private val tractorDao = database.tractorDao()
    private val customerDao = database.customerDao()
    private val jobEntryDao = database.jobEntryDao()
    private val expenseDao = database.expenseDao()
    private val withdrawalDao = database.withdrawalDao()
    private val appSettingsDao = database.appSettingsDao()

    // 1. App Settings
    val settingsFlow: Flow<AppSettingsEntity?> = appSettingsDao.getSettings()

    suspend fun getSettings(): AppSettingsEntity {
        return appSettingsDao.getSettingsOnce() ?: AppSettingsEntity()
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        appSettingsDao.insertOrUpdateSettings(settings)
    }

    suspend fun setActivePartner(partnerName: String, partnerPhone: String) {
        val current = getSettings()
        appSettingsDao.insertOrUpdateSettings(
            current.copy(
                activePartnerName = partnerName,
                activePartnerPhone = partnerPhone
            )
        )
    }

    // 2. Partners
    val allPartners: Flow<List<PartnerEntity>> = partnerDao.getAllPartners()

    suspend fun addPartner(partner: PartnerEntity): Long = partnerDao.insertPartner(partner)

    suspend fun updatePartner(partner: PartnerEntity) = partnerDao.updatePartner(partner)

    suspend fun deletePartner(partner: PartnerEntity) = partnerDao.deletePartner(partner)

    // 3. Tractors
    val allTractors: Flow<List<TractorEntity>> = tractorDao.getAllTractors()

    suspend fun addTractor(tractor: TractorEntity): Long = tractorDao.insertTractor(tractor)

    suspend fun updateTractor(tractor: TractorEntity) = tractorDao.updateTractor(tractor)

    suspend fun deleteTractor(tractor: TractorEntity) = tractorDao.deleteTractor(tractor)

    // 4. Customers
    val allCustomers: Flow<List<CustomerEntity>> = customerDao.getAllCustomers()
    val customersWithDue: Flow<List<CustomerEntity>> = customerDao.getCustomersWithDue()

    fun searchCustomers(query: String): Flow<List<CustomerEntity>> = customerDao.searchCustomers(query)

    suspend fun getCustomerById(id: Long): CustomerEntity? = customerDao.getCustomerById(id)

    suspend fun addOrFindCustomer(name: String, phone: String, location: String): Long {
        val customers = customerDao.getAllCustomers().firstOrNull() ?: emptyList()
        val existing = customers.find { it.name.trim().equals(name.trim(), ignoreCase = true) }
        val cleanPhone = com.example.ui.components.cleanPhoneNumber(phone)
        return if (existing != null) {
            // Update phone/location if existing was empty
            if ((existing.phone.isBlank() && cleanPhone.isNotBlank()) || (existing.location.isBlank() && location.isNotBlank())) {
                customerDao.updateCustomer(
                    existing.copy(
                        phone = if (existing.phone.isBlank()) cleanPhone else existing.phone,
                        location = if (existing.location.isBlank()) location.trim() else existing.location
                    )
                )
            }
            existing.id
        } else {
            customerDao.insertCustomer(
                CustomerEntity(
                    name = name.trim(),
                    phone = cleanPhone,
                    location = location.trim(),
                    totalBilled = 0.0,
                    totalPaid = 0.0,
                    balanceDue = 0.0
                )
            )
        }
    }

    suspend fun updateCustomer(customer: CustomerEntity) = customerDao.updateCustomer(customer)

    // 5. Job Entries
    val allJobs: Flow<List<JobEntryEntity>> = jobEntryDao.getAllJobs()
    val totalReceived: Flow<Double?> = jobEntryDao.getTotalReceived()
    val totalPending: Flow<Double?> = jobEntryDao.getTotalPending()

    fun getJobsForCustomer(customerId: Long): Flow<List<JobEntryEntity>> =
        jobEntryDao.getJobsForCustomer(customerId)

    suspend fun saveJobEntry(
        job: JobEntryEntity,
        linkedExpense: ExpenseEntity? = null
    ): Long {
        var customerId = job.customerId
        if (customerId <= 0) {
            customerId = addOrFindCustomer(job.customerName, job.customerPhone, job.customerLocation)
        }

        val jobId = jobEntryDao.insertJob(job.copy(customerId = customerId))

        // If optional linked expense was provided, add it
        if (linkedExpense != null && linkedExpense.amount > 0) {
            expenseDao.insertExpense(
                linkedExpense.copy(relatedJobId = jobId)
            )
        }

        // Recalculate customer statistics
        recalculateCustomerStats(customerId)

        return jobId
    }

    suspend fun recordCustomerPayment(
        customerId: Long,
        amount: Double,
        paymentMethod: String,
        dateMillis: Long,
        notes: String,
        addedByPartner: String
    ): Long {
        val customer = customerDao.getCustomerById(customerId) ?: return 0L
        val cleanPhone = com.example.ui.components.cleanPhoneNumber(customer.phone)
        val job = JobEntryEntity(
            customerId = customer.id,
            customerName = customer.name,
            customerPhone = cleanPhone,
            customerLocation = customer.location,
            operatorName = addedByPartner,
            tractorId = 0L,
            tractorLabel = "Payment Received",
            workType = "Payment Received",
            startTimeMillis = dateMillis,
            endTimeMillis = dateMillis,
            durationMinutes = 0L,
            hourlyRate = 0.0,
            totalAmount = 0.0,
            amountReceived = amount,
            pendingAmount = -amount,
            addedByPartner = addedByPartner,
            notes = if (notes.isNotBlank()) "$paymentMethod: $notes" else "Payment received via $paymentMethod",
            isSynced = true,
            createdAt = System.currentTimeMillis()
        )
        val jobId = jobEntryDao.insertJob(job)
        recalculateCustomerStats(customerId)
        return jobId
    }

    suspend fun deleteJob(job: JobEntryEntity) {
        jobEntryDao.deleteJob(job)
        recalculateCustomerStats(job.customerId)
    }

    private suspend fun recalculateCustomerStats(customerId: Long) {
        val customer = customerDao.getCustomerById(customerId) ?: return
        val jobs = jobEntryDao.getJobsForCustomer(customerId).firstOrNull() ?: emptyList()

        val totalBilled = jobs.sumOf { it.totalAmount }
        val totalPaid = jobs.sumOf { it.amountReceived }
        val balanceDue = maxOf(0.0, totalBilled - totalPaid)

        customerDao.updateCustomer(
            customer.copy(
                totalBilled = totalBilled,
                totalPaid = totalPaid,
                balanceDue = balanceDue,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // 6. Expenses
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val totalExpenses: Flow<Double?> = expenseDao.getTotalExpenses()

    suspend fun addExpense(expense: ExpenseEntity): Long = expenseDao.insertExpense(expense)

    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.updateExpense(expense)

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)

    // 7. Withdrawals
    val allWithdrawals: Flow<List<WithdrawalEntity>> = withdrawalDao.getAllWithdrawals()
    val totalWithdrawn: Flow<Double?> = withdrawalDao.getTotalWithdrawn()

    suspend fun addWithdrawal(withdrawal: WithdrawalEntity): Long =
        withdrawalDao.insertWithdrawal(withdrawal)

    suspend fun updateWithdrawal(withdrawal: WithdrawalEntity) =
        withdrawalDao.updateWithdrawal(withdrawal)

    suspend fun deleteWithdrawal(withdrawal: WithdrawalEntity) =
        withdrawalDao.deleteWithdrawal(withdrawal)

    // 8. Offline & Cloud Sync simulation
    suspend fun triggerSync() {
        val current = getSettings()
        appSettingsDao.insertOrUpdateSettings(
            current.copy(lastSyncTime = System.currentTimeMillis())
        )
    }
}

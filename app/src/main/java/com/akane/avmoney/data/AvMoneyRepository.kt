package com.akane.avmoney.data

import android.content.Context
import com.akane.avmoney.domain.CategoryClassifier
import com.akane.avmoney.domain.TransactionParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.util.Locale

class AvMoneyRepository private constructor(context: Context) {

    private val db = AvMoneyDatabase(context.applicationContext)

    private val _budgetConfig = MutableStateFlow(db.getBudgetConfig())
    val budgetConfig: StateFlow<BudgetConfig> = _budgetConfig.asStateFlow()

    private val _categories = MutableStateFlow(db.getCategories())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    private val _expenses = MutableStateFlow(db.getExpenses())
    val expenses: StateFlow<List<ExpenseItem>> = _expenses.asStateFlow()

    private val _pendingTransactions = MutableStateFlow(db.getPendingTransactions())
    val pendingTransactions: StateFlow<List<PendingTransaction>> = _pendingTransactions.asStateFlow()

    private val _merchantRules = MutableStateFlow(db.getMerchantRules())
    val merchantRules: StateFlow<List<MerchantRule>> = _merchantRules.asStateFlow()

    private val _monitoredApps = MutableStateFlow(db.getMonitoredApps())
    val monitoredApps: StateFlow<List<MonitoredApp>> = _monitoredApps.asStateFlow()

    private val _toasts = MutableSharedFlow<BudgetToastEvent>(extraBufferCapacity = 8)
    val toasts: SharedFlow<BudgetToastEvent> = _toasts.asSharedFlow()

    fun refreshAll() {
        _budgetConfig.value = db.getBudgetConfig()
        _categories.value = db.getCategories()
        _expenses.value = db.getExpenses()
        _pendingTransactions.value = db.getPendingTransactions()
        _merchantRules.value = db.getMerchantRules()
        _monitoredApps.value = db.getMonitoredApps()
    }

    fun toggleDarkMode() {
        val updated = _budgetConfig.value.copy(isDarkMode = !_budgetConfig.value.isDarkMode)
        db.saveBudgetConfig(updated)
        _budgetConfig.value = updated
    }

    fun saveSetupAndAllocations(
        period: String,
        periodDays: Int,
        startDate: String,
        endDate: String,
        initialBalance: Long,
        categories: List<CategoryItem>
    ) {
        val updated = _budgetConfig.value.copy(
            period = period,
            periodDays = periodDays,
            startDate = startDate,
            endDate = endDate,
            initialBalance = initialBalance,
            isConfigured = true
        )
        db.saveBudgetConfig(updated)
        db.replaceCategories(categories)
        db.clearExpenses()
        refreshAll()
        emitToast("Anggaran ${formatRupiah(initialBalance)} siap dipantau", ToastLevel.SUCCESS)
    }

    fun addManualExpense(categoryId: String, amount: Long, note: String) {
        val cat = _categories.value.firstOrNull { it.id == categoryId } ?: return
        val item = ExpenseItem(
            categoryId = cat.id,
            categoryName = cat.name,
            amount = amount,
            note = note.ifBlank { cat.name },
            sourceApp = "Manual",
            timestamp = System.currentTimeMillis(),
            isAutoCaptured = false
        )
        db.insertExpense(item)
        _expenses.value = db.getExpenses()
        checkCategoryThresholdAndToast(cat, amount)
    }

    fun deleteExpense(id: Long) {
        db.deleteExpense(id)
        _expenses.value = db.getExpenses()
        emitToast("Riwayat transaksi dihapus", ToastLevel.INFO)
    }

    fun isPackageMonitored(packageName: String): MonitoredApp? {
        return _monitoredApps.value.firstOrNull { it.packageName == packageName && it.enabled }
    }

    fun processIncomingNotification(
        packageName: String,
        appName: String,
        title: String,
        text: String,
        bypassDuplicateCheck: Boolean = false
    ): PendingTransaction? {
        val parsed = TransactionParser.parse(title, text, appName) ?: return null

        if (!bypassDuplicateCheck && db.hasRecentDuplicatePending(parsed.amount, packageName, text)) {
            return null
        }

        val currentCats = db.getCategories()
        val rules = db.getMerchantRules()
        val classification = CategoryClassifier.classify(
            parsed = parsed,
            rawTitle = title,
            rawText = text,
            categories = currentCats,
            learnedRules = rules
        )

        val pending = PendingTransaction(
            amount = parsed.amount,
            type = parsed.type,
            sourceAppName = appName,
            sourcePackage = packageName,
            rawTitle = title,
            rawText = text,
            merchantName = parsed.merchantName,
            suggestedCategoryId = classification.suggestedCategoryId,
            suggestedCategoryName = classification.suggestedCategoryName,
            confidence = classification.confidence,
            reason = classification.reason,
            createdAt = System.currentTimeMillis(),
            status = PendingStatus.PENDING
        )

        val newId = db.insertPending(pending)
        val saved = pending.copy(id = newId)
        _pendingTransactions.value = db.getPendingTransactions()
        return saved
    }

    fun confirmPendingTransaction(
        pendingId: Long,
        categoryId: String,
        customNote: String? = null,
        customAmount: Long? = null,
        rememberMerchant: Boolean = false
    ): Boolean {
        val pending = db.getPendingById(pendingId) ?: return false
        if (pending.status != PendingStatus.PENDING) return false
        val cat = db.getCategories().firstOrNull { it.id == categoryId } ?: return false

        val finalAmount = (customAmount ?: pending.amount).coerceAtLeast(1L)
        val finalNote = customNote?.takeIf { it.isNotBlank() } ?: pending.merchantName.ifBlank { pending.rawTitle }

        db.insertExpense(
            ExpenseItem(
                categoryId = cat.id,
                categoryName = cat.name,
                amount = finalAmount,
                note = finalNote,
                sourceApp = pending.sourceAppName,
                timestamp = pending.createdAt,
                isAutoCaptured = true
            )
        )
        db.updatePendingStatus(pendingId, PendingStatus.CONFIRMED)

        if (rememberMerchant && pending.merchantName.length >= 2) {
            db.upsertMerchantRule(
                MerchantRule(
                    merchantKey = pending.merchantName.trim().lowercase(Locale.ROOT),
                    categoryId = cat.id,
                    categoryName = cat.name
                )
            )
        }

        refreshAll()
        checkCategoryThresholdAndToast(cat, finalAmount)
        return true
    }

    fun dismissPendingTransaction(pendingId: Long) {
        db.updatePendingStatus(pendingId, PendingStatus.DISMISSED)
        _pendingTransactions.value = db.getPendingTransactions()
        emitToast("Transaksi diabaikan", ToastLevel.INFO)
    }

    fun toggleMonitoredApp(packageName: String, enabled: Boolean) {
        val current = _monitoredApps.value.firstOrNull { it.packageName == packageName } ?: return
        db.upsertMonitoredApp(current.copy(enabled = enabled))
        _monitoredApps.value = db.getMonitoredApps()
    }

    fun addCustomMonitoredApp(packageName: String, displayName: String) {
        val pkg = packageName.trim()
        val name = displayName.trim().ifBlank { pkg }
        if (pkg.isBlank()) return
        db.upsertMonitoredApp(MonitoredApp(pkg, name, true))
        _monitoredApps.value = db.getMonitoredApps()
        emitToast("$name ditambahkan ke pemantauan", ToastLevel.SUCCESS)
    }

    fun deleteMerchantRule(merchantKey: String) {
        db.deleteMerchantRule(merchantKey)
        _merchantRules.value = db.getMerchantRules()
        emitToast("Aturan merchant dihapus", ToastLevel.INFO)
    }

    fun resetBudgetSession() {
        db.resetBudgetSession()
        refreshAll()
        emitToast("Periode anggaran di-reset", ToastLevel.INFO)
    }

    fun emitToast(message: String, level: ToastLevel = ToastLevel.INFO) {
        _toasts.tryEmit(BudgetToastEvent(message, level))
    }

    private fun checkCategoryThresholdAndToast(category: CategoryItem, justSpent: Long) {
        val totalSpentInCat = _expenses.value
            .filter { it.categoryId == category.id }
            .sumOf { it.amount }
        val remaining = category.allocated - totalSpentInCat
        val pct = if (category.allocated > 0) (remaining.toDouble() / category.allocated.toDouble()) * 100.0 else 0.0

        when {
            remaining < 0 -> emitToast(
                "Defisit! ${category.name} minus ${formatRupiah(-remaining)}",
                ToastLevel.ERROR
            )
            pct <= 15.0 -> emitToast(
                "Kritis! Sisa ${category.name} tinggal ${formatRupiah(remaining)}",
                ToastLevel.ERROR
            )
            pct <= 40.0 -> emitToast(
                "Hati-hati, sisa ${category.name} tinggal ${formatRupiah(remaining)}",
                ToastLevel.WARNING
            )
            else -> emitToast(
                "Tercatat ${formatRupiah(justSpent)} di ${category.name}",
                ToastLevel.SUCCESS
            )
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AvMoneyRepository? = null

        fun getInstance(context: Context): AvMoneyRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AvMoneyRepository(context).also { INSTANCE = it }
            }
        }

        fun formatRupiah(amount: Long): String {
            val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
            val sign = if (amount < 0) "-" else ""
            return "${sign}Rp ${nf.format(kotlin.math.abs(amount))}"
        }
    }
}

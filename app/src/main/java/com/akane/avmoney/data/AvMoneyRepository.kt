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

    fun getCategoryEffectiveBudget(category: CategoryItem, entries: List<ExpenseItem> = _expenses.value): Long {
        val catIncome = entries
            .filter { it.categoryId == category.id && it.entryType == EntryType.INCOME }
            .sumOf { it.amount }
        return category.allocated + catIncome
    }

    fun getCategorySpent(categoryId: String, entries: List<ExpenseItem> = _expenses.value): Long {
        return entries
            .filter { it.categoryId == categoryId && it.entryType == EntryType.EXPENSE }
            .sumOf { it.amount }
    }

    fun getCategoryRemaining(category: CategoryItem, entries: List<ExpenseItem> = _expenses.value): Long {
        return getCategoryEffectiveBudget(category, entries) - getCategorySpent(category.id, entries)
    }

    fun getTotalIncome(entries: List<ExpenseItem> = _expenses.value): Long {
        return entries.filter { it.entryType == EntryType.INCOME }.sumOf { it.amount }
    }

    fun getTotalSpent(entries: List<ExpenseItem> = _expenses.value): Long {
        return entries.filter { it.entryType == EntryType.EXPENSE }.sumOf { it.amount }
    }

    fun getTotalRemaining(
        config: BudgetConfig = _budgetConfig.value,
        entries: List<ExpenseItem> = _expenses.value
    ): Long {
        return config.initialBalance + getTotalIncome(entries) - getTotalSpent(entries)
    }

    fun addManualTransaction(
        categoryId: String,
        amount: Long,
        note: String,
        entryType: EntryType = EntryType.EXPENSE
    ): Boolean {
        if (amount <= 0L) {
            emitToast("Nominal harus lebih dari Rp 0", ToastLevel.WARNING)
            return false
        }
        val cat = _categories.value.firstOrNull { it.id == categoryId } ?: return false

        if (entryType == EntryType.EXPENSE) {
            val catRemaining = getCategoryRemaining(cat)
            if (amount > catRemaining) {
                emitToast(
                    "Ditolak! Sisa ${cat.name} hanya ${formatRupiah(catRemaining.coerceAtLeast(0L))}",
                    ToastLevel.ERROR
                )
                return false
            }
            val totalRemaining = getTotalRemaining()
            if (amount > totalRemaining) {
                emitToast(
                    "Ditolak! Total saldo tersisa hanya ${formatRupiah(totalRemaining.coerceAtLeast(0L))}",
                    ToastLevel.ERROR
                )
                return false
            }
        }

        val item = ExpenseItem(
            categoryId = cat.id,
            categoryName = cat.name,
            amount = amount,
            note = note.ifBlank { if (entryType == EntryType.INCOME) "Pemasukan ${cat.name}" else cat.name },
            sourceApp = "Manual",
            timestamp = System.currentTimeMillis(),
            isAutoCaptured = false,
            entryType = entryType
        )
        db.insertExpense(item)
        _expenses.value = db.getExpenses()
        if (entryType == EntryType.INCOME) {
            emitToast("Pemasukan +${formatRupiah(amount)} masuk ke ${cat.name}", ToastLevel.SUCCESS)
        } else {
            checkCategoryThresholdAndToast(cat, amount)
        }
        return true
    }

    fun addManualExpense(categoryId: String, amount: Long, note: String): Boolean {
        return addManualTransaction(categoryId, amount, note, EntryType.EXPENSE)
    }

    fun deleteExpense(id: Long) {
        val target = _expenses.value.firstOrNull { it.id == id } ?: return
        if (target.entryType == EntryType.INCOME) {
            val cat = _categories.value.firstOrNull { it.id == target.categoryId }
            if (cat != null) {
                val afterCatRemaining = getCategoryRemaining(cat) - target.amount
                if (afterCatRemaining < 0L) {
                    emitToast(
                        "Tidak bisa hapus pemasukan: sisa ${cat.name} akan minus",
                        ToastLevel.ERROR
                    )
                    return
                }
            }
            val afterTotalRemaining = getTotalRemaining() - target.amount
            if (afterTotalRemaining < 0L) {
                emitToast("Tidak bisa hapus pemasukan: total saldo akan minus", ToastLevel.ERROR)
                return
            }
        }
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
        rememberMerchant: Boolean = false,
        entryType: EntryType? = null
    ): Boolean {
        val pending = db.getPendingById(pendingId) ?: return false
        if (pending.status != PendingStatus.PENDING) return false
        val currentCats = db.getCategories()
        val cat = currentCats.firstOrNull { it.id == categoryId } ?: return false

        val finalType = entryType ?: if (pending.type == TransactionType.INCOME) EntryType.INCOME else EntryType.EXPENSE
        val finalAmount = (customAmount ?: pending.amount).coerceAtLeast(1L)
        val currentEntries = db.getExpenses()
        val currentConfig = db.getBudgetConfig()

        if (finalType == EntryType.EXPENSE) {
            val catRemaining = getCategoryRemaining(cat, currentEntries)
            if (finalAmount > catRemaining) {
                emitToast(
                    "Ditolak! Sisa ${cat.name} hanya ${formatRupiah(catRemaining.coerceAtLeast(0L))}",
                    ToastLevel.ERROR
                )
                return false
            }
            val totalRemaining = getTotalRemaining(currentConfig, currentEntries)
            if (finalAmount > totalRemaining) {
                emitToast(
                    "Ditolak! Total saldo tersisa hanya ${formatRupiah(totalRemaining.coerceAtLeast(0L))}",
                    ToastLevel.ERROR
                )
                return false
            }
        }

        val finalNote = customNote?.takeIf { it.isNotBlank() } ?: pending.merchantName.ifBlank { pending.rawTitle }

        db.insertExpense(
            ExpenseItem(
                categoryId = cat.id,
                categoryName = cat.name,
                amount = finalAmount,
                note = finalNote,
                sourceApp = pending.sourceAppName,
                timestamp = pending.createdAt,
                isAutoCaptured = true,
                entryType = finalType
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
        if (finalType == EntryType.INCOME) {
            emitToast("Pemasukan +${formatRupiah(finalAmount)} masuk ke ${cat.name}", ToastLevel.SUCCESS)
        } else {
            checkCategoryThresholdAndToast(cat, finalAmount)
        }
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
        val effectiveBudget = getCategoryEffectiveBudget(category)
        val remaining = getCategoryRemaining(category)
        val pct = if (effectiveBudget > 0) (remaining.toDouble() / effectiveBudget.toDouble()) * 100.0 else 0.0

        when {
            remaining <= 0L -> emitToast(
                "Budget ${category.name} habis (Rp 0 tersisa)",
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

package com.akane.avmoney.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AvMoneyDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE budget_config (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                period TEXT NOT NULL,
                period_days INTEGER NOT NULL,
                start_date TEXT NOT NULL,
                end_date TEXT NOT NULL,
                initial_balance INTEGER NOT NULL,
                is_dark_mode INTEGER NOT NULL DEFAULT 1,
                is_configured INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE categories (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                icon_key TEXT NOT NULL,
                allocated INTEGER NOT NULL DEFAULT 0,
                sort_order INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category_id TEXT NOT NULL,
                category_name TEXT NOT NULL,
                amount INTEGER NOT NULL,
                note TEXT NOT NULL,
                source_app TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                is_auto_captured INTEGER NOT NULL DEFAULT 0,
                entry_type TEXT NOT NULL DEFAULT 'EXPENSE'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE pending_transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount INTEGER NOT NULL,
                type TEXT NOT NULL,
                source_app_name TEXT NOT NULL,
                source_package TEXT NOT NULL,
                raw_title TEXT NOT NULL,
                raw_text TEXT NOT NULL,
                merchant_name TEXT NOT NULL,
                suggested_category_id TEXT,
                suggested_category_name TEXT,
                confidence TEXT NOT NULL,
                reason TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'PENDING'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE merchant_rules (
                merchant_key TEXT PRIMARY KEY,
                category_id TEXT NOT NULL,
                category_name TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE monitored_apps (
                package_name TEXT PRIMARY KEY,
                display_name TEXT NOT NULL,
                enabled INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        // Seed default budget_config
        val defaultConfig = ContentValues().apply {
            put("id", 1)
            put("period", "Bulanan")
            put("period_days", 30)
            put("start_date", "")
            put("end_date", "")
            put("initial_balance", 0L)
            put("is_dark_mode", 1)
            put("is_configured", 0)
        }
        db.insert("budget_config", null, defaultConfig)

        // Seed default Indonesian bank & e-wallet monitored apps
        PresetData.DEFAULT_MONITORED_APPS.forEach { app ->
            val cv = ContentValues().apply {
                put("package_name", app.packageName)
                put("display_name", app.displayName)
                put("enabled", if (app.enabled) 1 else 0)
            }
            db.insert("monitored_apps", null, cv)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE expenses ADD COLUMN entry_type TEXT NOT NULL DEFAULT 'EXPENSE'")
        }
    }

    fun getBudgetConfig(): BudgetConfig {
        readableDatabase.rawQuery("SELECT * FROM budget_config WHERE id = 1", null).use { c ->
            if (c.moveToFirst()) {
                return BudgetConfig(
                    period = c.getString(c.getColumnIndexOrThrow("period")),
                    periodDays = c.getInt(c.getColumnIndexOrThrow("period_days")),
                    startDate = c.getString(c.getColumnIndexOrThrow("start_date")),
                    endDate = c.getString(c.getColumnIndexOrThrow("end_date")),
                    initialBalance = c.getLong(c.getColumnIndexOrThrow("initial_balance")),
                    isDarkMode = c.getInt(c.getColumnIndexOrThrow("is_dark_mode")) == 1,
                    isConfigured = c.getInt(c.getColumnIndexOrThrow("is_configured")) == 1
                )
            }
        }
        return BudgetConfig()
    }

    fun saveBudgetConfig(config: BudgetConfig) {
        val cv = ContentValues().apply {
            put("id", 1)
            put("period", config.period)
            put("period_days", config.periodDays)
            put("start_date", config.startDate)
            put("end_date", config.endDate)
            put("initial_balance", config.initialBalance)
            put("is_dark_mode", if (config.isDarkMode) 1 else 0)
            put("is_configured", if (config.isConfigured) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("budget_config", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getCategories(): List<CategoryItem> {
        val result = mutableListOf<CategoryItem>()
        readableDatabase.rawQuery("SELECT * FROM categories ORDER BY sort_order ASC", null).use { c ->
            while (c.moveToNext()) {
                result.add(
                    CategoryItem(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        iconKey = c.getString(c.getColumnIndexOrThrow("icon_key")),
                        allocated = c.getLong(c.getColumnIndexOrThrow("allocated")),
                        sortOrder = c.getInt(c.getColumnIndexOrThrow("sort_order"))
                    )
                )
            }
        }
        return result
    }

    fun replaceCategories(categories: List<CategoryItem>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("categories", null, null)
            categories.forEachIndexed { idx, cat ->
                val cv = ContentValues().apply {
                    put("id", cat.id)
                    put("name", cat.name)
                    put("icon_key", cat.iconKey)
                    put("allocated", cat.allocated)
                    put("sort_order", idx)
                }
                db.insert("categories", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getExpenses(): List<ExpenseItem> {
        val result = mutableListOf<ExpenseItem>()
        readableDatabase.rawQuery("SELECT * FROM expenses ORDER BY timestamp DESC, id DESC", null).use { c ->
            val entryTypeIdx = c.getColumnIndex("entry_type")
            while (c.moveToNext()) {
                val parsedType = if (entryTypeIdx >= 0 && !c.isNull(entryTypeIdx)) {
                    runCatching { EntryType.valueOf(c.getString(entryTypeIdx)) }.getOrDefault(EntryType.EXPENSE)
                } else {
                    EntryType.EXPENSE
                }
                result.add(
                    ExpenseItem(
                        id = c.getLong(c.getColumnIndexOrThrow("id")),
                        categoryId = c.getString(c.getColumnIndexOrThrow("category_id")),
                        categoryName = c.getString(c.getColumnIndexOrThrow("category_name")),
                        amount = c.getLong(c.getColumnIndexOrThrow("amount")),
                        note = c.getString(c.getColumnIndexOrThrow("note")),
                        sourceApp = c.getString(c.getColumnIndexOrThrow("source_app")),
                        timestamp = c.getLong(c.getColumnIndexOrThrow("timestamp")),
                        isAutoCaptured = c.getInt(c.getColumnIndexOrThrow("is_auto_captured")) == 1,
                        entryType = parsedType
                    )
                )
            }
        }
        return result
    }

    fun insertExpense(item: ExpenseItem): Long {
        val cv = ContentValues().apply {
            put("category_id", item.categoryId)
            put("category_name", item.categoryName)
            put("amount", item.amount)
            put("note", item.note)
            put("source_app", item.sourceApp)
            put("timestamp", item.timestamp)
            put("is_auto_captured", if (item.isAutoCaptured) 1 else 0)
            put("entry_type", item.entryType.name)
        }
        return writableDatabase.insert("expenses", null, cv)
    }

    fun deleteExpense(id: Long) {
        writableDatabase.delete("expenses", "id = ?", arrayOf(id.toString()))
    }

    fun clearExpenses() {
        writableDatabase.delete("expenses", null, null)
    }

    fun getPendingTransactions(): List<PendingTransaction> {
        val result = mutableListOf<PendingTransaction>()
        readableDatabase.rawQuery(
            "SELECT * FROM pending_transactions WHERE status = 'PENDING' ORDER BY created_at DESC, id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(cursorToPending(c))
            }
        }
        return result
    }

    fun getPendingById(id: Long): PendingTransaction? {
        readableDatabase.rawQuery(
            "SELECT * FROM pending_transactions WHERE id = ?",
            arrayOf(id.toString())
        ).use { c ->
            if (c.moveToFirst()) return cursorToPending(c)
        }
        return null
    }

    private fun cursorToPending(c: android.database.Cursor): PendingTransaction {
        val sugIdIdx = c.getColumnIndexOrThrow("suggested_category_id")
        val sugNameIdx = c.getColumnIndexOrThrow("suggested_category_name")
        return PendingTransaction(
            id = c.getLong(c.getColumnIndexOrThrow("id")),
            amount = c.getLong(c.getColumnIndexOrThrow("amount")),
            type = runCatching { TransactionType.valueOf(c.getString(c.getColumnIndexOrThrow("type"))) }
                .getOrDefault(TransactionType.UNKNOWN),
            sourceAppName = c.getString(c.getColumnIndexOrThrow("source_app_name")),
            sourcePackage = c.getString(c.getColumnIndexOrThrow("source_package")),
            rawTitle = c.getString(c.getColumnIndexOrThrow("raw_title")),
            rawText = c.getString(c.getColumnIndexOrThrow("raw_text")),
            merchantName = c.getString(c.getColumnIndexOrThrow("merchant_name")),
            suggestedCategoryId = if (c.isNull(sugIdIdx)) null else c.getString(sugIdIdx),
            suggestedCategoryName = if (c.isNull(sugNameIdx)) null else c.getString(sugNameIdx),
            confidence = runCatching {
                ClassificationConfidence.valueOf(c.getString(c.getColumnIndexOrThrow("confidence")))
            }.getOrDefault(ClassificationConfidence.AMBIGUOUS),
            reason = c.getString(c.getColumnIndexOrThrow("reason")),
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            status = runCatching { PendingStatus.valueOf(c.getString(c.getColumnIndexOrThrow("status"))) }
                .getOrDefault(PendingStatus.PENDING)
        )
    }

    fun hasRecentDuplicatePending(amount: Long, sourcePackage: String, rawText: String, windowMs: Long = 30_000L): Boolean {
        val since = System.currentTimeMillis() - windowMs
        readableDatabase.rawQuery(
            """
            SELECT COUNT(*) FROM pending_transactions
            WHERE amount = ? AND source_package = ? AND raw_text = ? AND created_at >= ?
            """.trimIndent(),
            arrayOf(amount.toString(), sourcePackage, rawText, since.toString())
        ).use { c ->
            return c.moveToFirst() && c.getInt(0) > 0
        }
    }

    fun insertPending(item: PendingTransaction): Long {
        val cv = ContentValues().apply {
            put("amount", item.amount)
            put("type", item.type.name)
            put("source_app_name", item.sourceAppName)
            put("source_package", item.sourcePackage)
            put("raw_title", item.rawTitle)
            put("raw_text", item.rawText)
            put("merchant_name", item.merchantName)
            put("suggested_category_id", item.suggestedCategoryId)
            put("suggested_category_name", item.suggestedCategoryName)
            put("confidence", item.confidence.name)
            put("reason", item.reason)
            put("created_at", item.createdAt)
            put("status", item.status.name)
        }
        return writableDatabase.insert("pending_transactions", null, cv)
    }

    fun updatePendingStatus(id: Long, status: PendingStatus) {
        val cv = ContentValues().apply { put("status", status.name) }
        writableDatabase.update("pending_transactions", cv, "id = ?", arrayOf(id.toString()))
    }

    fun getMerchantRules(): List<MerchantRule> {
        val result = mutableListOf<MerchantRule>()
        readableDatabase.rawQuery("SELECT * FROM merchant_rules ORDER BY created_at DESC", null).use { c ->
            while (c.moveToNext()) {
                result.add(
                    MerchantRule(
                        merchantKey = c.getString(c.getColumnIndexOrThrow("merchant_key")),
                        categoryId = c.getString(c.getColumnIndexOrThrow("category_id")),
                        categoryName = c.getString(c.getColumnIndexOrThrow("category_name")),
                        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at"))
                    )
                )
            }
        }
        return result
    }

    fun upsertMerchantRule(rule: MerchantRule) {
        val cv = ContentValues().apply {
            put("merchant_key", rule.merchantKey.trim().lowercase())
            put("category_id", rule.categoryId)
            put("category_name", rule.categoryName)
            put("created_at", rule.createdAt)
        }
        writableDatabase.insertWithOnConflict("merchant_rules", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteMerchantRule(merchantKey: String) {
        writableDatabase.delete("merchant_rules", "merchant_key = ?", arrayOf(merchantKey))
    }

    fun getMonitoredApps(): List<MonitoredApp> {
        val result = mutableListOf<MonitoredApp>()
        readableDatabase.rawQuery("SELECT * FROM monitored_apps ORDER BY display_name ASC", null).use { c ->
            while (c.moveToNext()) {
                result.add(
                    MonitoredApp(
                        packageName = c.getString(c.getColumnIndexOrThrow("package_name")),
                        displayName = c.getString(c.getColumnIndexOrThrow("display_name")),
                        enabled = c.getInt(c.getColumnIndexOrThrow("enabled")) == 1
                    )
                )
            }
        }
        return result
    }

    fun upsertMonitoredApp(app: MonitoredApp) {
        val cv = ContentValues().apply {
            put("package_name", app.packageName)
            put("display_name", app.displayName)
            put("enabled", if (app.enabled) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("monitored_apps", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun resetBudgetSession() {
        val currentTheme = getBudgetConfig().isDarkMode
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("categories", null, null)
            db.delete("expenses", null, null)
            val cv = ContentValues().apply {
                put("id", 1)
                put("period", "Bulanan")
                put("period_days", 30)
                put("start_date", "")
                put("end_date", "")
                put("initial_balance", 0L)
                put("is_dark_mode", if (currentTheme) 1 else 0)
                put("is_configured", 0)
            }
            db.insertWithOnConflict("budget_config", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DB_NAME = "av_money.db"
        private const val DB_VERSION = 2
    }
}

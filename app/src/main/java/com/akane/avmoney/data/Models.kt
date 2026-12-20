package com.akane.avmoney.data

data class BudgetConfig(
    val period: String = "Bulanan",
    val periodDays: Int = 30,
    val startDate: String = "",
    val endDate: String = "",
    val initialBalance: Long = 0L,
    val isDarkMode: Boolean = true,
    val isConfigured: Boolean = false
)

data class CategoryItem(
    val id: String,
    val name: String,
    val iconKey: String = "tag",
    val allocated: Long = 0L,
    val sortOrder: Int = 0
)

enum class EntryType(val label: String) {
    EXPENSE("Pengeluaran"),
    INCOME("Pemasukan")
}

data class ExpenseItem(
    val id: Long = 0L,
    val categoryId: String,
    val categoryName: String,
    val amount: Long,
    val note: String,
    val sourceApp: String = "Manual",
    val timestamp: Long = System.currentTimeMillis(),
    val isAutoCaptured: Boolean = false,
    val entryType: EntryType = EntryType.EXPENSE
)

enum class TransactionType(val label: String) {
    EXPENSE("Pengeluaran"),
    TOP_UP("Top Up"),
    TRANSFER("Transfer"),
    INCOME("Pemasukan"),
    UNKNOWN("Tidak Menentu")
}

enum class ClassificationConfidence(val label: String) {
    HIGH("Auto-Klasifikasi"),
    MEDIUM("Saran"),
    AMBIGUOUS("Perlu Dipilih")
}

enum class PendingStatus {
    PENDING,
    CONFIRMED,
    DISMISSED
}

data class PendingTransaction(
    val id: Long = 0L,
    val amount: Long,
    val type: TransactionType,
    val sourceAppName: String,
    val sourcePackage: String,
    val rawTitle: String,
    val rawText: String,
    val merchantName: String,
    val suggestedCategoryId: String?,
    val suggestedCategoryName: String?,
    val confidence: ClassificationConfidence,
    val reason: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: PendingStatus = PendingStatus.PENDING
)

data class MerchantRule(
    val merchantKey: String,
    val categoryId: String,
    val categoryName: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class MonitoredApp(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean = true
)

data class BudgetToastEvent(
    val message: String,
    val level: ToastLevel = ToastLevel.INFO
)

enum class ToastLevel {
    INFO,
    SUCCESS,
    WARNING,
    ERROR
}

object PresetData {
    val PRESET_CATEGORIES = listOf(
        CategoryItem(id = "cat_listrik", name = "Listrik", iconKey = "zap", sortOrder = 0),
        CategoryItem(id = "cat_kuota", name = "Kuota Internet", iconKey = "wifi", sortOrder = 1),
        CategoryItem(id = "cat_makan", name = "Makan/Minum", iconKey = "coffee", sortOrder = 2),
        CategoryItem(id = "cat_pribadi", name = "Kebutuhan Pribadi", iconKey = "shopping-bag", sortOrder = 3),
        CategoryItem(id = "cat_kendaraan", name = "Bensin/Transport", iconKey = "car", sortOrder = 4),
        CategoryItem(id = "cat_tabungan", name = "Tabungan", iconKey = "piggy-bank", sortOrder = 5),
        CategoryItem(id = "cat_hiburan", name = "Hiburan", iconKey = "gamepad-2", sortOrder = 6)
    )

    val DEFAULT_MONITORED_APPS = listOf(
        MonitoredApp("com.bca", "BCA mobile", true),
        MonitoredApp("com.bca.mybca.omni.android", "myBCA", true),
        MonitoredApp("com.bcadigital.blu", "blu by BCA Digital", true),
        MonitoredApp("id.bmri.livin", "Livin' by Mandiri", true),
        MonitoredApp("id.co.bri.brimo", "BRImo", true),
        MonitoredApp("src.com.bni", "BNI Mobile", true),
        MonitoredApp("id.bni.wondr", "wondr by BNI", true),
        MonitoredApp("id.co.bankbkemobile.digitalbank", "SeaBank", true),
        MonitoredApp("com.jago.digitalBanking", "Bank Jago", true),
        MonitoredApp("com.gojek.gopay", "GoPay", true),
        MonitoredApp("com.gojek.app", "Gojek", true),
        MonitoredApp("ovo.id", "OVO", true),
        MonitoredApp("id.dana", "DANA", true),
        MonitoredApp("com.shopee.id", "Shopee / ShopeePay", true),
        MonitoredApp("com.shopeepay.id", "ShopeePay", true),
        MonitoredApp("com.grabtaxi.passenger", "Grab", true),
        MonitoredApp("com.telkom.mwallet", "LinkAja", true),
        MonitoredApp("id.flip", "Flip", true),
        MonitoredApp("com.bsm.activity2", "BSI Mobile", true),
        MonitoredApp("id.co.cimbniaga.mobile.android", "OCTO Mobile", true),
        MonitoredApp("com.btpn.dc", "Jenius", true),
        MonitoredApp("com.allobank.app", "Allo Bank", true)
    )
}

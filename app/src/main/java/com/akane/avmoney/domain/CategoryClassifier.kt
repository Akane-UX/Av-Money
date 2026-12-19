package com.akane.avmoney.domain

import com.akane.avmoney.data.CategoryItem
import com.akane.avmoney.data.ClassificationConfidence
import com.akane.avmoney.data.MerchantRule
import com.akane.avmoney.data.TransactionType
import java.util.Locale

data class ClassificationResult(
    val suggestedCategoryId: String?,
    val suggestedCategoryName: String?,
    val confidence: ClassificationConfidence,
    val reason: String
)

object CategoryClassifier {

    private data class KeywordBucket(
        val targetPresetId: String,
        val categoryNameHints: List<String>,
        val keywords: List<String>
    )

    private val BUCKETS = listOf(
        KeywordBucket(
            targetPresetId = "cat_makan",
            categoryNameHints = listOf("makan", "minum", "food", "jajan", "konsumsi"),
            keywords = listOf(
                "makan", "minum", "kopi", "coffee", "cafe", "kafe", "resto", "restaurant",
                "warung", "warteg", "nasi", "mie", "bakso", "soto", "ayam", "sate", "geprek",
                "jajan", "snack", "roti", "bakery", "martabak", "boba", "tea", "teh",
                "gofood", "grabfood", "shopeefood", "fore", "kenangan", "janji jiwa",
                "starbucks", "mixue", "gacoan", "hokben", "kfc", "mcd", "mcdonald",
                "burger", "pizza", "solaria", "chatime", "kantin", "angkringan", "padang",
                "bubur", "seblak", "dimsum", "sushi", "ramen", "indomaret", "alfamart",
                "alfamidi", "lawson", "familymart", "point coffee", "tuku", "tomoro",
                "richeese", "yoshinoya", "marugame", "es teh", "jus", "juice", "kue"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_kendaraan",
            categoryNameHints = listOf("bensin", "transport", "kendaraan", "ojek", "parkir"),
            keywords = listOf(
                "bensin", "pertamina", "pertalite", "pertamax", "shell", "spbu", "vivo",
                "parkir", "tol", "e-toll", "goride", "gocar", "grabcar", "grabbike",
                "maxim", "indrive", "bluebird", "transjakarta", "krl", "mrt", "lrt",
                "kai", "kereta", "ojek", "tambal ban", "bengkel", "servis motor",
                "cuci motor", "oli", "mypertamina"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_listrik",
            categoryNameHints = listOf("listrik", "pln", "token", "utilitas"),
            keywords = listOf(
                "pln", "listrik", "token listrik", "tagihan listrik", "pln mobile"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_kuota",
            categoryNameHints = listOf("kuota", "internet", "pulsa", "wifi", "data"),
            keywords = listOf(
                "kuota", "pulsa", "paket data", "telkomsel", "mytelkomsel", "indosat",
                "im3", "xl", "axis", "tri", "smartfren", "by.u", "byu", "wifi",
                "indihome", "biznet", "firstmedia", "myrepublic", "iconnet"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_hiburan",
            categoryNameHints = listOf("hiburan", "game", "entertainment", "nonton"),
            keywords = listOf(
                "spotify", "netflix", "youtube", "disney", "vidio", "steam",
                "playstation", "xbox", "nintendo", "valorant", "mobile legends",
                "mlbb", "genshin", "bioskop", "xxi", "cgv", "cinepolis", "tix id",
                "karaoke", "billiard", "game", "roblox", "discord", "nitro", "cinema"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_pribadi",
            categoryNameHints = listOf("pribadi", "belanja", "kebutuhan", "shopping"),
            keywords = listOf(
                "sabun", "sampo", "skincare", "parfum", "potong rambut", "barbershop",
                "laundry", "apotek", "kimia farma", "halodoc", "obat", "dokter",
                "klinik", "baju", "celana", "sepatu", "uniqlo", "fotokopi", "print",
                "alat tulis", "gramedia", "kos", "kost", "guardian", "watsons", "sociolla"
            )
        ),
        KeywordBucket(
            targetPresetId = "cat_tabungan",
            categoryNameHints = listOf("tabungan", "nabung", "investasi", "saving"),
            keywords = listOf(
                "tabungan", "nabung", "bibit", "reksadana", "emas", "pegadaian",
                "deposito", "saham", "stockbit", "ajaib", "pluang"
            )
        )
    )

    fun classify(
        parsed: ParsedTransaction,
        rawTitle: String,
        rawText: String,
        categories: List<CategoryItem>,
        learnedRules: List<MerchantRule>
    ): ClassificationResult {
        if (categories.isEmpty()) {
            return ClassificationResult(
                suggestedCategoryId = null,
                suggestedCategoryName = null,
                confidence = ClassificationConfidence.AMBIGUOUS,
                reason = "Belum ada kategori aktif"
            )
        }

        val haystack = "${parsed.merchantName} $rawTitle $rawText".lowercase(Locale.ROOT)
        val merchantLower = parsed.merchantName.lowercase(Locale.ROOT).trim()

        // 1. Check user-learned merchant rules first (exact or substring match)
        val matchedRule = learnedRules.firstOrNull { rule ->
            val key = rule.merchantKey.lowercase(Locale.ROOT).trim()
            key.length >= 2 && (merchantLower.contains(key) || haystack.contains(key))
        }
        if (matchedRule != null) {
            val activeCat = categories.firstOrNull { it.id == matchedRule.categoryId }
            if (activeCat != null) {
                return ClassificationResult(
                    suggestedCategoryId = activeCat.id,
                    suggestedCategoryName = activeCat.name,
                    confidence = ClassificationConfidence.HIGH,
                    reason = "Cocok dengan aturan merchant '${matchedRule.merchantKey}'"
                )
            }
        }

        // 2. Top-up, Transfer, Income, and Unknown always stay AMBIGUOUS in Waiting Room
        if (parsed.type == TransactionType.TOP_UP) {
            return ClassificationResult(
                suggestedCategoryId = null,
                suggestedCategoryName = null,
                confidence = ClassificationConfidence.AMBIGUOUS,
                reason = "Transaksi Top Up (tujuan pengeluaran belum menentu)"
            )
        }
        if (parsed.type == TransactionType.TRANSFER) {
            return ClassificationResult(
                suggestedCategoryId = null,
                suggestedCategoryName = null,
                confidence = ClassificationConfidence.AMBIGUOUS,
                reason = "Transaksi Transfer (pilih kategori tujuan secara manual)"
            )
        }
        if (parsed.type == TransactionType.INCOME) {
            return ClassificationResult(
                suggestedCategoryId = null,
                suggestedCategoryName = null,
                confidence = ClassificationConfidence.AMBIGUOUS,
                reason = "Terdeteksi dana masuk (perlu konfirmasi apakah dicatat)"
            )
        }

        // 3. Direct match against custom category names
        val customMatch = categories.firstOrNull { cat ->
            val catName = cat.name.lowercase(Locale.ROOT)
            catName.length >= 3 && haystack.contains(catName)
        }
        if (customMatch != null) {
            return ClassificationResult(
                suggestedCategoryId = customMatch.id,
                suggestedCategoryName = customMatch.name,
                confidence = ClassificationConfidence.HIGH,
                reason = "Cocok langsung dengan kategori '${customMatch.name}'"
            )
        }

        // 4. Match against Indonesian merchant & keyword dictionary
        for (bucket in BUCKETS) {
            val matchedKeyword = bucket.keywords.firstOrNull { kw ->
                containsWordOrPhrase(haystack, kw)
            }
            if (matchedKeyword != null) {
                val targetCat = categories.firstOrNull { it.id == bucket.targetPresetId }
                    ?: categories.firstOrNull { cat ->
                        val lowerName = cat.name.lowercase(Locale.ROOT)
                        bucket.categoryNameHints.any { lowerName.contains(it) }
                    }
                if (targetCat != null) {
                    return ClassificationResult(
                        suggestedCategoryId = targetCat.id,
                        suggestedCategoryName = targetCat.name,
                        confidence = ClassificationConfidence.HIGH,
                        reason = "Terdeteksi kata kunci '$matchedKeyword'"
                    )
                }
            }
        }

        // 5. Fallback: ambiguous -> goes to Waiting Room for user decision
        return ClassificationResult(
            suggestedCategoryId = null,
            suggestedCategoryName = null,
            confidence = ClassificationConfidence.AMBIGUOUS,
            reason = "Jenis transaksi belum jelas — pilih kategori di Ruang Tunggu"
        )
    }

    private fun containsWordOrPhrase(haystack: String, keyword: String): Boolean {
        if (keyword.length <= 3) {
            val regex = Regex("""(?i)(?:^|[^a-z0-9])${Regex.escape(keyword)}(?:$|[^a-z0-9])""")
            return regex.containsMatchIn(haystack)
        }
        return haystack.contains(keyword)
    }
}

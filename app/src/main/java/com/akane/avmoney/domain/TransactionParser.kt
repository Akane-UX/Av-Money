package com.akane.avmoney.domain

import com.akane.avmoney.data.TransactionType
import java.util.Locale

data class ParsedTransaction(
    val amount: Long,
    val type: TransactionType,
    val merchantName: String,
    val summaryNote: String
)

object TransactionParser {

    private val OTP_OR_SECURITY_KEYWORDS = listOf(
        "otp", "kode verifikasi", "verification code", "kode rahasia",
        "jangan berikan kode", "jangan bagikan", "pin anda", "cvv",
        "one time password", "login baru", "masuk akun", "reset password",
        "aktivasi", "kode keamanan"
    )

    private val PROMO_ONLY_KEYWORDS = listOf(
        "diskon hingga", "cashback hingga", "voucher gratis", "promo spesial",
        "klaim sekarang", "yuk belanja", "serbu promo", "flash sale",
        "gratis ongkir", "jangan lewatkan", "khusus hari ini", "pakai kode"
    )

    private val TRANSACTION_ACTION_KEYWORDS = listOf(
        "berhasil", "sukses", "terbayar", "dibayar", "pembayaran", "bayar",
        "transaksi", "qris", "debit", "keluar", "terpotong", "dipotong",
        "top up", "top-up", "topup", "isi saldo", "transfer", "kirim uang",
        "tarik tunai", "masuk", "diterima", "paid", "payment", "purchase",
        "beli", "pembelian", "tagihan", "autodebet", "pengeluaran"
    )

    private val TOP_UP_KEYWORDS = listOf(
        "top up", "top-up", "topup", "isi saldo", "tambah saldo",
        "pengisian saldo", "virtual account dana", "virtual account ovo",
        "virtual account gopay", "virtual account shopeepay",
        "va dana", "va ovo", "va gopay", "va shopeepay"
    )

    private val TRANSFER_KEYWORDS = listOf(
        "transfer ke", "transfer berhasil ke", "berhasil transfer",
        "kirim uang", "pindah dana", "bi-fast", "bifast",
        "tarik tunai", "transfer antar", "transfer dana"
    )

    private val INCOME_KEYWORDS = listOf(
        "dana masuk", "uang masuk", "transfer masuk", "berhasil diterima",
        "telah diterima", "menerima dana", "menerima transfer", "anda menerima",
        "kredit sebesar", "refund berhasil", "cashback diterima", "gaji masuk"
    )

    private val EXPENSE_KEYWORDS = listOf(
        "pembayaran", "bayar", "qris", "transaksi berhasil", "transaksi debit",
        "debit sebesar", "pembelian", "beli", "tagihan", "autodebet",
        "paid", "payment", "purchase", "terbayar", "pengeluaran", "order"
    )

    // Matches Rp 25.000, Rp25.000, Rp 1.250.000,00, IDR 50,000.00, IDR 50.000, Rp15000
    private val CURRENCY_REGEX = Regex(
        """(?i)(?:rp\.?|idr)\s*([0-9]{1,3}(?:[.,][0-9]{3})+|[0-9]{3,})(?:[.,]([0-9]{2}))?(?!\d)"""
    )

    private val MERCHANT_PATTERNS = listOf(
        Regex("""(?i)(?:qris(?:\s+di|\s+ke)?|pembayaran(?:\s+di|\s+ke|\s+untuk)?|bayar(?:\s+di|\s+ke|\s+untuk)?|transaksi\s+di|pembelian\s+di|belanja\s+di|merchant)\s+([A-Za-z0-9][A-Za-z0-9 &.'/\-]{1,42})"""),
        Regex("""(?i)(?:transfer(?:\s+berhasil)?\s+ke|kirim(?:\s+uang)?\s+ke|top[\s-]?up(?:\s+ke)?|isi\s+saldo)\s+([A-Za-z0-9][A-Za-z0-9 &.'/\-]{1,42})"""),
        Regex("""(?i)(?:di|ke|kepada)\s+([A-Za-z0-9][A-Za-z0-9 &.'/\-]{2,40})""")
    )

    private val MERCHANT_STOP_WORDS = listOf(
        " sebesar", " senilai", " sejumlah", " rp", " idr", " berhasil",
        " sukses", " pada ", " tanggal", " tgl", " jam", " pukul",
        " dari ", " menggunakan ", " via ", " dengan ", " ref", " no.",
        " saldo", " sisa"
    )

    fun parse(title: String, text: String, sourceAppName: String): ParsedTransaction? {
        val combined = listOf(title.trim(), text.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" — ")
        if (combined.isBlank()) return null

        val lower = combined.lowercase(Locale.ROOT)

        // 1. Security first: never parse OTP or login/security notifications
        if (OTP_OR_SECURITY_KEYWORDS.any { lower.contains(it) }) {
            return null
        }

        // 2. Ignore pure promotional ads unless they clearly confirm a completed transaction
        val hasAction = TRANSACTION_ACTION_KEYWORDS.any { lower.contains(it) }
        val isPromoOnly = PROMO_ONLY_KEYWORDS.any { lower.contains(it) } && !lower.contains("berhasil") && !lower.contains("terbayar")
        if (isPromoOnly || !hasAction) {
            return null
        }

        // 3. Extract nominal amount
        val amount = extractAmount(combined) ?: return null
        if (amount < 500L) return null // Ignore tiny non-transaction numbers

        // 4. Detect transaction type
        val type = detectType(lower)

        // 5. Extract merchant / clean description
        val merchant = extractMerchant(combined, title, sourceAppName, type)

        val summary = when {
            merchant.isNotBlank() && !merchant.equals(sourceAppName, ignoreCase = true) -> merchant
            title.isNotBlank() -> title.trim().take(48)
            else -> "${type.label} via $sourceAppName"
        }

        return ParsedTransaction(
            amount = amount,
            type = type,
            merchantName = merchant,
            summaryNote = summary
        )
    }

    fun extractAmount(input: String): Long? {
        val match = CURRENCY_REGEX.find(input) ?: return null
        val integerPartRaw = match.groupValues[1]
        val digitsOnly = integerPartRaw.replace(".", "").replace(",", "")
        return digitsOnly.toLongOrNull()
    }

    private fun detectType(lower: String): TransactionType {
        // Order matters: Top-up & Income & Transfer before generic Expense
        if (TOP_UP_KEYWORDS.any { lower.contains(it) }) {
            return TransactionType.TOP_UP
        }
        if (INCOME_KEYWORDS.any { lower.contains(it) }) {
            return TransactionType.INCOME
        }
        if (TRANSFER_KEYWORDS.any { lower.contains(it) } && !lower.contains("qris")) {
            return TransactionType.TRANSFER
        }
        if (EXPENSE_KEYWORDS.any { lower.contains(it) }) {
            return TransactionType.EXPENSE
        }
        return TransactionType.UNKNOWN
    }

    private fun extractMerchant(
        combined: String,
        title: String,
        sourceAppName: String,
        type: TransactionType
    ): String {
        for (pattern in MERCHANT_PATTERNS) {
            val match = pattern.find(combined)
            if (match != null) {
                var candidate = match.groupValues[1].trim()
                val lowerCand = candidate.lowercase(Locale.ROOT)
                var cutIdx = candidate.length
                for (stop in MERCHANT_STOP_WORDS) {
                    val idx = lowerCand.indexOf(stop)
                    if (idx in 1 until cutIdx) {
                        cutIdx = idx
                    }
                }
                candidate = candidate.substring(0, cutIdx)
                    .trim(' ', '.', ',', '-', ':', ';', '(', ')', '—')
                if (candidate.length >= 2 && !candidate.all { it.isDigit() }) {
                    return candidate.take(40)
                }
            }
        }
        return when (type) {
            TransactionType.TOP_UP -> "Top Up ($sourceAppName)"
            TransactionType.TRANSFER -> "Transfer ($sourceAppName)"
            else -> title.trim().ifBlank { sourceAppName }.take(40)
        }
    }
}

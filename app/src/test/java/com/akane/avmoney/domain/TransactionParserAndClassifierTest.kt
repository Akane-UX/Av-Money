package com.akane.avmoney.domain

import com.akane.avmoney.data.ClassificationConfidence
import com.akane.avmoney.data.MerchantRule
import com.akane.avmoney.data.PresetData
import com.akane.avmoney.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionParserAndClassifierTest {

    @Test
    fun ignoresOtpAndSecurityNotifications() {
        val otp = TransactionParser.parse(
            title = "BCA mobile",
            text = "Kode OTP Anda adalah 482910. Jangan berikan kode rahasia kepada siapapun. Rp 50.000",
            sourceAppName = "BCA mobile"
        )
        assertNull(otp)
    }

    @Test
    fun ignoresPromoOnlyNotifications() {
        val promo = TransactionParser.parse(
            title = "GoPay Promo Spesial",
            text = "Diskon hingga Rp 50.000 khusus hari ini! Klaim sekarang juga.",
            sourceAppName = "GoPay"
        )
        assertNull(promo)
    }

    @Test
    fun parsesQrisCoffeeExpenseAndAutoClassifiesToMakanMinum() {
        val parsed = TransactionParser.parse(
            title = "Pembayaran QRIS Berhasil",
            text = "Pembayaran QRIS di Kopi Kenangan sebesar Rp 28.000 berhasil.",
            sourceAppName = "Livin' by Mandiri"
        )
        assertNotNull(parsed)
        assertEquals(28_000L, parsed!!.amount)
        assertEquals(TransactionType.EXPENSE, parsed.type)

        val result = CategoryClassifier.classify(
            parsed = parsed,
            rawTitle = "Pembayaran QRIS Berhasil",
            rawText = "Pembayaran QRIS di Kopi Kenangan sebesar Rp 28.000 berhasil.",
            categories = PresetData.PRESET_CATEGORIES,
            learnedRules = emptyList()
        )
        assertEquals("cat_makan", result.suggestedCategoryId)
        assertEquals(ClassificationConfidence.HIGH, result.confidence)
    }

    @Test
    fun parsesTopUpAsAmbiguousWaitingRoom() {
        val parsed = TransactionParser.parse(
            title = "Top Up Berhasil",
            text = "Top Up OVO sebesar Rp 150.000 telah berhasil dari rekening BCA.",
            sourceAppName = "myBCA"
        )
        assertNotNull(parsed)
        assertEquals(150_000L, parsed!!.amount)
        assertEquals(TransactionType.TOP_UP, parsed.type)

        val result = CategoryClassifier.classify(
            parsed = parsed,
            rawTitle = "Top Up Berhasil",
            rawText = "Top Up OVO sebesar Rp 150.000 telah berhasil dari rekening BCA.",
            categories = PresetData.PRESET_CATEGORIES,
            learnedRules = emptyList()
        )
        assertNull(result.suggestedCategoryId)
        assertEquals(ClassificationConfidence.AMBIGUOUS, result.confidence)
    }

    @Test
    fun parsesTransferAsAmbiguousWaitingRoom() {
        val parsed = TransactionParser.parse(
            title = "Transfer BI-FAST Berhasil",
            text = "Berhasil transfer ke Budi Santoso sebesar IDR 200,000.00",
            sourceAppName = "SeaBank"
        )
        assertNotNull(parsed)
        assertEquals(200_000L, parsed!!.amount)
        assertEquals(TransactionType.TRANSFER, parsed.type)

        val result = CategoryClassifier.classify(
            parsed = parsed,
            rawTitle = "Transfer BI-FAST Berhasil",
            rawText = "Berhasil transfer ke Budi Santoso sebesar IDR 200,000.00",
            categories = PresetData.PRESET_CATEGORIES,
            learnedRules = emptyList()
        )
        assertNull(result.suggestedCategoryId)
        assertEquals(ClassificationConfidence.AMBIGUOUS, result.confidence)
    }

    @Test
    fun appliesLearnedMerchantRuleOverDefaultAmbiguity() {
        val parsed = TransactionParser.parse(
            title = "Transaksi QRIS Berhasil",
            text = "Pembayaran di KIOS PAK SLAMET sebesar Rp 18.000 berhasil.",
            sourceAppName = "BRImo"
        )
        assertNotNull(parsed)

        val rule = MerchantRule(
            merchantKey = "kios pak slamet",
            categoryId = "cat_makan",
            categoryName = "Makan/Minum"
        )
        val result = CategoryClassifier.classify(
            parsed = parsed!!,
            rawTitle = "Transaksi QRIS Berhasil",
            rawText = "Pembayaran di KIOS PAK SLAMET sebesar Rp 18.000 berhasil.",
            categories = PresetData.PRESET_CATEGORIES,
            learnedRules = listOf(rule)
        )
        assertEquals("cat_makan", result.suggestedCategoryId)
        assertEquals(ClassificationConfidence.HIGH, result.confidence)
    }

    @Test
    fun parsesIncomingTransferAsIncomeForWaitingRoom() {
        val parsed = TransactionParser.parse(
            title = "Dana Masuk Berhasil",
            text = "Dana masuk dari Transfer BCA sebesar Rp 250.000 telah diterima.",
            sourceAppName = "BCA mobile"
        )
        assertNotNull(parsed)
        assertEquals(250_000L, parsed!!.amount)
        assertEquals(TransactionType.INCOME, parsed.type)

        val result = CategoryClassifier.classify(
            parsed = parsed,
            rawTitle = "Dana Masuk Berhasil",
            rawText = "Dana masuk dari Transfer BCA sebesar Rp 250.000 telah diterima.",
            categories = PresetData.PRESET_CATEGORIES,
            learnedRules = emptyList()
        )
        assertNull(result.suggestedCategoryId)
        assertEquals(ClassificationConfidence.AMBIGUOUS, result.confidence)
    }
}

package com.akane.avmoney.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.BudgetConfig
import com.akane.avmoney.data.CategoryItem
import com.akane.avmoney.data.EntryType
import com.akane.avmoney.data.ExpenseItem
import com.akane.avmoney.data.PendingTransaction
import com.akane.avmoney.ui.components.AvIcons
import com.akane.avmoney.ui.components.GlassPanel
import com.akane.avmoney.ui.components.formatNumberGrouping
import com.akane.avmoney.ui.components.formatTimestampShort
import com.akane.avmoney.ui.components.parseDigitsToLong
import com.akane.avmoney.ui.theme.LocalAvColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    config: BudgetConfig,
    categories: List<CategoryItem>,
    expenses: List<ExpenseItem>,
    pendingTransactions: List<PendingTransaction>,
    isListenerEnabled: Boolean,
    onOpenWaitingRoom: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onAddTransaction: (categoryId: String, amount: Long, note: String, entryType: EntryType) -> Boolean,
    onDeleteExpense: (Long) -> Unit
) {
    val colors = LocalAvColors.current
    val totalIncome = expenses.filter { it.entryType == EntryType.INCOME }.sumOf { it.amount }
    val totalSpent = expenses.filter { it.entryType == EntryType.EXPENSE }.sumOf { it.amount }
    val effectiveTotalBudget = config.initialBalance + totalIncome
    val remaining = (effectiveTotalBudget - totalSpent).coerceAtLeast(0L)
    val mainProgress = if (effectiveTotalBudget > 0) {
        (remaining.toFloat() / effectiveTotalBudget.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var selectedEntryType by remember { mutableStateOf(EntryType.EXPENSE) }
    var amountInput by remember { mutableStateOf("") }
    var selectedCatId by remember(categories) { mutableStateOf(categories.firstOrNull()?.id ?: "") }
    var noteInput by remember { mutableStateOf("") }

    val selectedCat = categories.firstOrNull { it.id == selectedCatId }
    val selectedCatRemaining = if (selectedCat != null) {
        val catInc = expenses.filter { it.categoryId == selectedCat.id && it.entryType == EntryType.INCOME }.sumOf { it.amount }
        val catExp = expenses.filter { it.categoryId == selectedCat.id && it.entryType == EntryType.EXPENSE }.sumOf { it.amount }
        (selectedCat.allocated + catInc - catExp).coerceAtLeast(0L)
    } else 0L
    val typedAmount = parseDigitsToLong(amountInput)
    val exceedsCategoryBudget = selectedEntryType == EntryType.EXPENSE && typedAmount > 0L && typedAmount > selectedCatRemaining
    val exceedsTotalBudget = selectedEntryType == EntryType.EXPENSE && typedAmount > 0L && typedAmount > remaining

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Waiting Room Banner
        if (pendingTransactions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.warning.copy(alpha = 0.14f))
                    .border(1.dp, colors.warning.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenWaitingRoom)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.warning.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AvIcons.Inbox,
                            contentDescription = null,
                            tint = colors.warning,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${pendingTransactions.size} transaksi di Ruang Tunggu",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap untuk pilih kategori (Pengeluaran / Pemasukan)",
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = AvIcons.ArrowRight,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 2. Notification Access Prompt Banner
        if (!isListenerEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenNotificationAccess)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = AvIcons.Bell,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Aktifkan Auto-Baca Notifikasi Transaksi",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "100% lokal di HP • Tanpa login bank • Anti-OTP",
                            color = colors.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                Text(
                    text = "Aktifkan",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceHover)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // 3. Bento Hero Card — Total Saldo Tersisa, Terpakai & Pemasukan
        GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp, padding = 22.dp) {
            Text(
                text = "TOTAL SALDO TERSISA (${config.period.uppercase()})",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = AvMoneyRepository.formatRupiah(remaining),
                color = if (remaining <= 0L) colors.danger else colors.textPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )

            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.progressTrack)
                    .border(1.dp, colors.border, CircleShape)
            ) {
                val barColor = when {
                    remaining <= 0L || mainProgress <= 0.15f -> colors.danger
                    mainProgress <= 0.40f -> colors.warning
                    else -> colors.progressFill
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(mainProgress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.progressTrack)
                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TOTAL TERPAKAI",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AvMoneyRepository.formatRupiah(totalSpent),
                        color = colors.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (totalIncome > 0L) "TOTAL BUDGET (+MASUK)" else "ANGGARAN AWAL",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AvMoneyRepository.formatRupiah(effectiveTotalBudget),
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (totalIncome > 0L) {
                        Text(
                            text = "+${AvMoneyRepository.formatRupiah(totalIncome)} pemasukan",
                            color = colors.success,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 4. Bento Card — Sisa per Alokasi
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AvIcons.LayoutGrid,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sisa per Alokasi",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categories.forEach { cat ->
                    val incomeInCat = expenses
                        .filter { it.categoryId == cat.id && it.entryType == EntryType.INCOME }
                        .sumOf { it.amount }
                    val spentInCat = expenses
                        .filter { it.categoryId == cat.id && it.entryType == EntryType.EXPENSE }
                        .sumOf { it.amount }
                    val effectiveBudget = cat.allocated + incomeInCat
                    val left = (effectiveBudget - spentInCat).coerceAtLeast(0L)
                    val ratio = if (effectiveBudget > 0) (left.toFloat() / effectiveBudget.toFloat()).coerceIn(0f, 1f) else 0f
                    val barColor = when {
                        left <= 0L || ratio <= 0.15f -> colors.danger
                        ratio <= 0.40f -> colors.warning
                        else -> colors.progressFill
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = AvIcons.forKey(cat.iconKey),
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = cat.name,
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = AvMoneyRepository.formatRupiah(left),
                                color = if (left <= 0L) colors.danger else colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(colors.progressTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(barColor)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Terpakai ${AvMoneyRepository.formatRupiah(spentInCat)}",
                                color = colors.textMuted,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (incomeInCat > 0L) {
                                    "Budget ${AvMoneyRepository.formatRupiah(effectiveBudget)} (+${AvMoneyRepository.formatRupiah(incomeInCat)})"
                                } else {
                                    "Budget ${AvMoneyRepository.formatRupiah(effectiveBudget)}"
                                },
                                color = if (incomeInCat > 0L) colors.success else colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Bento Card — Catat Pengeluaran / Pemasukan Manual (dengan Proteksi Minus)
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedEntryType == EntryType.INCOME) "Catat Pemasukan" else "Catat Pengeluaran",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))

            // Mode Switcher: Pengeluaran (-) vs Pemasukan (+)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EntryType.entries.forEach { mode ->
                    val active = selectedEntryType == mode
                    val activeBg = if (mode == EntryType.INCOME) colors.success.copy(alpha = 0.2f) else colors.pillAccentBg
                    val activeFg = if (mode == EntryType.INCOME) colors.success else colors.pillAccentFg
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) activeBg else colors.surface)
                            .clickable { selectedEntryType = mode }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (mode == EntryType.INCOME) "+ Pemasukan" else "- Pengeluaran",
                            color = if (active) activeFg else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = formatNumberGrouping(it) },
                prefix = { Text("Rp ", color = colors.textMuted, fontWeight = FontWeight.SemiBold) },
                placeholder = { Text("Nominal", color = colors.textMuted, fontSize = 14.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.inputBg,
                    unfocusedContainerColor = colors.inputBg,
                    focusedBorderColor = if (exceedsCategoryBudget || exceedsTotalBudget) colors.danger else colors.textSecondary,
                    unfocusedBorderColor = if (exceedsCategoryBudget || exceedsTotalBudget) colors.danger else colors.borderStrong,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )

            if (selectedCat != null && selectedEntryType == EntryType.EXPENSE) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        exceedsCategoryBudget -> "Melebihi sisa ${selectedCat.name} (${AvMoneyRepository.formatRupiah(selectedCatRemaining)}) — tidak bisa minus"
                        exceedsTotalBudget -> "Melebihi total saldo tersisa (${AvMoneyRepository.formatRupiah(remaining)}) — tidak bisa minus"
                        else -> "Tersedia di ${selectedCat.name}: ${AvMoneyRepository.formatRupiah(selectedCatRemaining)}"
                    },
                    color = if (exceedsCategoryBudget || exceedsTotalBudget) colors.danger else colors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = if (exceedsCategoryBudget || exceedsTotalBudget) FontWeight.SemiBold else FontWeight.Normal
                )
            } else if (selectedCat != null && selectedEntryType == EntryType.INCOME) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Pemasukan akan menambah saldo & alokasi kategori ${selectedCat.name}",
                    color = colors.success,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val active = selectedCatId == cat.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) colors.pillAccentBg else colors.surface)
                            .border(
                                1.dp,
                                if (active) colors.pillAccentBg else colors.border,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedCatId = cat.id }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = cat.name,
                            color = if (active) colors.pillAccentFg else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                placeholder = {
                    Text(
                        text = if (selectedEntryType == EntryType.INCOME) "Catatan (mis. Uang saku / Transfer masuk)" else "Catatan (mis. Kopi / Makan siang)",
                        color = colors.textMuted,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.inputBg,
                    unfocusedContainerColor = colors.inputBg,
                    focusedBorderColor = colors.textSecondary,
                    unfocusedBorderColor = colors.borderStrong,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )

            Spacer(Modifier.height(12.dp))
            val canSubmit = typedAmount > 0L && selectedCatId.isNotBlank() && !exceedsCategoryBudget && !exceedsTotalBudget
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        when {
                            !canSubmit -> colors.surface
                            selectedEntryType == EntryType.INCOME -> colors.success.copy(alpha = 0.2f)
                            else -> colors.surfaceHover
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            !canSubmit -> colors.border
                            selectedEntryType == EntryType.INCOME -> colors.success.copy(alpha = 0.5f)
                            else -> colors.borderStrong
                        },
                        RoundedCornerShape(14.dp)
                    )
                    .clickable {
                        if (typedAmount > 0L && selectedCatId.isNotBlank()) {
                            val ok = onAddTransaction(selectedCatId, typedAmount, noteInput.trim(), selectedEntryType)
                            if (ok) {
                                amountInput = ""
                                noteInput = ""
                            }
                        }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = AvIcons.Check,
                        contentDescription = null,
                        tint = when {
                            !canSubmit -> colors.textMuted
                            selectedEntryType == EntryType.INCOME -> colors.success
                            else -> colors.textPrimary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (selectedEntryType == EntryType.INCOME) "Simpan Pemasukan (+)" else "Simpan Pengeluaran",
                        color = when {
                            !canSubmit -> colors.textMuted
                            selectedEntryType == EntryType.INCOME -> colors.success
                            else -> colors.textPrimary
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 6. Bento Card — Riwayat Transaksi (Pengeluaran & Pemasukan)
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AvIcons.History,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Riwayat",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))

            if (expenses.isEmpty()) {
                Text(
                    text = "Belum ada transaksi tercatat di periode ini.",
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    expenses.take(30).forEach { exp ->
                        val isIncome = exp.entryType == EntryType.INCOME
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = exp.note,
                                        color = colors.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isIncome) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Masuk",
                                            color = colors.success,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.success.copy(alpha = 0.14f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    } else if (exp.isAutoCaptured) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = exp.sourceApp,
                                            color = colors.textSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.surfaceHover)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${exp.categoryName} • ${formatTimestampShort(exp.timestamp)}",
                                    color = colors.textMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isIncome) "+${AvMoneyRepository.formatRupiah(exp.amount)}" else "-${AvMoneyRepository.formatRupiah(exp.amount)}",
                                    color = if (isIncome) colors.success else colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = AvIcons.Trash,
                                    contentDescription = "Hapus",
                                    tint = colors.textMuted,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clickable { onDeleteExpense(exp.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

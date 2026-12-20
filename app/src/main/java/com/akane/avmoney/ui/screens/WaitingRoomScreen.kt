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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.CategoryItem
import com.akane.avmoney.data.ClassificationConfidence
import com.akane.avmoney.data.EntryType
import com.akane.avmoney.data.ExpenseItem
import com.akane.avmoney.data.PendingTransaction
import com.akane.avmoney.data.TransactionType
import com.akane.avmoney.ui.components.AvIcons
import com.akane.avmoney.ui.components.GlassPanel
import com.akane.avmoney.ui.components.formatTimestampShort
import com.akane.avmoney.ui.theme.LocalAvColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaitingRoomScreen(
    pendingList: List<PendingTransaction>,
    categories: List<CategoryItem>,
    expenses: List<ExpenseItem>,
    totalRemaining: Long,
    onConfirm: (pendingId: Long, categoryId: String, note: String, rememberMerchant: Boolean, entryType: EntryType) -> Boolean,
    onDismiss: (pendingId: Long) -> Unit,
    onSimulateQrisFood: () -> Unit,
    onSimulateTopUp: () -> Unit,
    onSimulateIncome: () -> Unit
) {
    val colors = LocalAvColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassPanel(modifier = Modifier.fillMaxWidth(), padding = 18.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AvIcons.Inbox,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Ruang Tunggu (${pendingList.size})",
                    color = colors.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tentukan apakah transaksi masuk sebagai Pengeluaran (-) atau Pemasukan (+) dan pilih kategori tujuannya.",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        }

        if (pendingList.isEmpty()) {
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Ruang tunggu kosong",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Saat notifikasi transaksi QRIS, m-banking, e-wallet, atau dana masuk diterima, Av-Money otomatis menaruhnya di sini.",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceHover)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSimulateQrisFood)
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Uji QRIS Kopi", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceHover)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSimulateTopUp)
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Uji Top Up", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.success.copy(alpha = 0.16f))
                        .border(1.dp, colors.success.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onSimulateIncome)
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+ Uji Notifikasi Pemasukan (Rp 250.000)", color = colors.success, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            pendingList.forEach { item ->
                PendingTransactionCard(
                    item = item,
                    categories = categories,
                    expenses = expenses,
                    totalRemaining = totalRemaining,
                    onConfirm = onConfirm,
                    onDismiss = onDismiss
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PendingTransactionCard(
    item: PendingTransaction,
    categories: List<CategoryItem>,
    expenses: List<ExpenseItem>,
    totalRemaining: Long,
    onConfirm: (pendingId: Long, categoryId: String, note: String, rememberMerchant: Boolean, entryType: EntryType) -> Boolean,
    onDismiss: (pendingId: Long) -> Unit
) {
    val colors = LocalAvColors.current
    var selectedEntryType by remember(item.id) {
        mutableStateOf(if (item.type == TransactionType.INCOME) EntryType.INCOME else EntryType.EXPENSE)
    }
    var selectedCatId by remember(item.id, categories) {
        mutableStateOf(item.suggestedCategoryId ?: categories.firstOrNull()?.id ?: "")
    }
    var noteText by remember(item.id) { mutableStateOf(item.merchantName) }
    var rememberMerchant by remember(item.id) { mutableStateOf(false) }

    val selectedCat = categories.firstOrNull { it.id == selectedCatId }
    val selectedCatRemaining = if (selectedCat != null) {
        val catInc = expenses.filter { it.categoryId == selectedCat.id && it.entryType == EntryType.INCOME }.sumOf { it.amount }
        val catExp = expenses.filter { it.categoryId == selectedCat.id && it.entryType == EntryType.EXPENSE }.sumOf { it.amount }
        (selectedCat.allocated + catInc - catExp).coerceAtLeast(0L)
    } else 0L
    val exceedsCategoryBudget = selectedEntryType == EntryType.EXPENSE && item.amount > selectedCatRemaining
    val exceedsTotalBudget = selectedEntryType == EntryType.EXPENSE && item.amount > totalRemaining
    val isBlockedByMinus = exceedsCategoryBudget || exceedsTotalBudget

    val badgeColor = when {
        item.type == TransactionType.INCOME -> colors.success
        item.confidence == ClassificationConfidence.HIGH || item.confidence == ClassificationConfidence.MEDIUM -> colors.success
        else -> colors.warning
    }

    GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, padding = 18.dp) {
        // Top metadata row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (item.type == TransactionType.INCOME) "Dana Masuk" else item.confidence.label,
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    text = "${item.type.label} • ${item.sourceAppName}",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = formatTimestampShort(item.createdAt),
                color = colors.textMuted,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = (if (selectedEntryType == EntryType.INCOME) "+" else "-") + AvMoneyRepository.formatRupiah(item.amount),
            color = if (selectedEntryType == EntryType.INCOME) colors.success else colors.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.reason,
            color = colors.textSecondary,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                text = "\"${item.rawText.ifBlank { item.rawTitle }}\"",
                color = colors.textMuted,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(12.dp))
        // Entry Type selector: Pengeluaran (-) vs Pemasukan (+)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EntryType.entries.forEach { mode ->
                val active = selectedEntryType == mode
                val activeBg = if (mode == EntryType.INCOME) colors.success.copy(alpha = 0.2f) else colors.pillAccentBg
                val activeFg = if (mode == EntryType.INCOME) colors.success else colors.pillAccentFg
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (active) activeBg else colors.surface)
                        .clickable { selectedEntryType = mode }
                        .padding(vertical = 8.dp),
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
        Text(
            text = if (selectedEntryType == EntryType.INCOME) "Masukkan pemasukan ke kategori:" else "Masukkan pengeluaran ke kategori:",
            color = colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))

        if (categories.isEmpty()) {
            Text(
                text = "Selesaikan setup budget terlebih dahulu agar kategori tersedia.",
                color = colors.danger,
                fontSize = 12.sp
            )
        } else {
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
        }

        if (selectedCat != null && selectedEntryType == EntryType.EXPENSE) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    exceedsCategoryBudget -> "Ditolak! Sisa ${selectedCat.name} hanya ${AvMoneyRepository.formatRupiah(selectedCatRemaining)} (tidak boleh minus)"
                    exceedsTotalBudget -> "Ditolak! Total saldo tersisa hanya ${AvMoneyRepository.formatRupiah(totalRemaining)} (tidak boleh minus)"
                    else -> "Sisa budget ${selectedCat.name}: ${AvMoneyRepository.formatRupiah(selectedCatRemaining)}"
                },
                color = if (isBlockedByMinus) colors.danger else colors.textMuted,
                fontSize = 11.sp,
                fontWeight = if (isBlockedByMinus) FontWeight.SemiBold else FontWeight.Normal
            )
        } else if (selectedCat != null && selectedEntryType == EntryType.INCOME) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Saldo & alokasi ${selectedCat.name} akan bertambah +${AvMoneyRepository.formatRupiah(item.amount)}",
                color = colors.success,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Catatan / Merchant", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.inputBg,
                unfocusedContainerColor = colors.inputBg,
                focusedBorderColor = colors.textSecondary,
                unfocusedBorderColor = colors.border,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedLabelColor = colors.textSecondary,
                unfocusedLabelColor = colors.textMuted
            )
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ingat merchant ini otomatis lain kali",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Switch(
                checked = rememberMerchant,
                onCheckedChange = { rememberMerchant = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.pillAccentFg,
                    checkedTrackColor = colors.pillAccentBg
                )
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp))
                    .clickable { onDismiss(item.id) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Abaikan", color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            selectedCatId.isBlank() || isBlockedByMinus -> colors.surface
                            selectedEntryType == EntryType.INCOME -> colors.success.copy(alpha = 0.22f)
                            else -> colors.pillAccentBg
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            selectedCatId.isBlank() || isBlockedByMinus -> colors.border
                            selectedEntryType == EntryType.INCOME -> colors.success.copy(alpha = 0.55f)
                            else -> colors.pillAccentBg
                        },
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = selectedCatId.isNotBlank()) {
                        onConfirm(item.id, selectedCatId, noteText.trim(), rememberMerchant, selectedEntryType)
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = AvIcons.Check,
                        contentDescription = null,
                        tint = when {
                            selectedCatId.isBlank() || isBlockedByMinus -> colors.textMuted
                            selectedEntryType == EntryType.INCOME -> colors.success
                            else -> colors.pillAccentFg
                        },
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (selectedEntryType == EntryType.INCOME) "Catat Pemasukan (+)" else "Konfirmasi & Catat",
                        color = when {
                            selectedCatId.isBlank() || isBlockedByMinus -> colors.textMuted
                            selectedEntryType == EntryType.INCOME -> colors.success
                            else -> colors.pillAccentFg
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.BudgetConfig
import com.akane.avmoney.data.CategoryItem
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
    onAddExpense: (categoryId: String, amount: Long, note: String) -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    val colors = LocalAvColors.current
    val totalSpent = expenses.sumOf { it.amount }
    val remaining = config.initialBalance - totalSpent
    val mainProgress = if (config.initialBalance > 0) {
        (remaining.toFloat() / config.initialBalance.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var amountInput by remember { mutableStateOf("") }
    var selectedCatId by remember(categories) { mutableStateOf(categories.firstOrNull()?.id ?: "") }
    var noteInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Waiting Room Banner (when pending transactions exist)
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
                            text = "Tap untuk pilih kategori atau konfirmasi cepat",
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

        // 2. Notification Access Prompt Banner (if not enabled yet)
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

        // 3. Bento Hero Card — Total Saldo Tersisa & Total Terpakai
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
                color = if (remaining < 0) colors.danger else colors.textPrimary,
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
                    remaining <= 0 || mainProgress <= 0.15f -> colors.danger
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ANGGARAN AWAL",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AvMoneyRepository.formatRupiah(config.initialBalance),
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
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
                    val spentInCat = expenses.filter { it.categoryId == cat.id }.sumOf { it.amount }
                    val left = cat.allocated - spentInCat
                    val ratio = if (cat.allocated > 0) (left.toFloat() / cat.allocated.toFloat()).coerceIn(0f, 1f) else 0f
                    val barColor = when {
                        left < 0 || ratio <= 0.15f -> colors.danger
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
                                color = if (left < 0) colors.danger else colors.textPrimary,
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
                                text = "Budget ${AvMoneyRepository.formatRupiah(cat.allocated)}",
                                color = colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Bento Card — Catat Pengeluaran Manual
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Catat Pengeluaran",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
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
                    focusedBorderColor = colors.textSecondary,
                    unfocusedBorderColor = colors.borderStrong,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )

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
                placeholder = { Text("Catatan (mis. Kopi / Makan siang)", color = colors.textMuted, fontSize = 13.sp) },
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceHover)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                    .clickable {
                        val amt = parseDigitsToLong(amountInput)
                        if (amt > 0L && selectedCatId.isNotBlank()) {
                            onAddExpense(selectedCatId, amt, noteInput.trim())
                            amountInput = ""
                            noteInput = ""
                        }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = AvIcons.Check,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Simpan",
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 6. Bento Card — Riwayat Transaksi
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
                    text = "Belum ada pengeluaran tercatat di periode ini.",
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    expenses.take(30).forEach { exp ->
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
                                    if (exp.isAutoCaptured) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = exp.sourceApp,
                                            color = colors.success,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.success.copy(alpha = 0.14f))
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
                                    text = "-${AvMoneyRepository.formatRupiah(exp.amount)}",
                                    color = colors.textPrimary,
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

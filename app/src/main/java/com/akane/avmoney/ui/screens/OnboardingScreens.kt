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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.CategoryItem
import com.akane.avmoney.data.PresetData
import com.akane.avmoney.ui.components.AvIcons
import com.akane.avmoney.ui.components.GlassPanel
import com.akane.avmoney.ui.components.formatNumberGrouping
import com.akane.avmoney.ui.components.parseDigitsToLong
import com.akane.avmoney.ui.theme.LocalAvColors
import java.util.UUID
import kotlin.math.roundToLong

@Composable
fun SetupScreen(
    initialPeriod: String,
    initialDays: Int,
    initialBalance: Long,
    onContinue: (period: String, days: Int, balance: Long) -> Unit
) {
    val colors = LocalAvColors.current
    var selectedPeriod by remember { mutableStateOf(initialPeriod.ifBlank { "Bulanan" }) }
    var customDaysText by remember { mutableStateOf(if (initialPeriod == "Kustom" && initialDays > 0) initialDays.toString() else "14") }
    var balanceText by remember {
        mutableStateOf(if (initialBalance > 0) formatNumberGrouping(initialBalance.toString()) else "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val periods = listOf("Harian" to 1, "Mingguan" to 7, "Bulanan" to 30, "Kustom" to 0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Mulai Perjalanan",
                color = colors.textPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Berapa anggaran yang Anda miliki untuk periode ini?",
                color = colors.textSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Periode Target",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                periods.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (label, _) ->
                            val active = selectedPeriod == label
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) colors.surfaceHover else colors.surface)
                                    .border(
                                        1.dp,
                                        if (active) colors.textSecondary else colors.border,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        selectedPeriod = label
                                        errorMsg = null
                                    }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) colors.textPrimary else colors.textSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            if (selectedPeriod == "Kustom") {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = customDaysText,
                    onValueChange = { customDaysText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Durasi Periode (Hari)", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.textSecondary,
                        unfocusedBorderColor = colors.borderStrong,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedLabelColor = colors.textSecondary,
                        unfocusedLabelColor = colors.textMuted
                    )
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Total Saldo Awal (Rp)",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = balanceText,
                onValueChange = { raw ->
                    balanceText = formatNumberGrouping(raw)
                    errorMsg = null
                },
                prefix = {
                    Text(
                        text = "Rp ",
                        color = colors.textMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                placeholder = {
                    Text("Contoh: 3.000.000", color = colors.textMuted, fontSize = 15.sp)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.inputBg,
                    unfocusedContainerColor = colors.inputBg,
                    focusedBorderColor = colors.textSecondary,
                    unfocusedBorderColor = colors.borderStrong,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )

            if (errorMsg != null) {
                Spacer(Modifier.height(8.dp))
                Text(text = errorMsg!!, color = colors.danger, fontSize = 12.sp)
            }

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceHover)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(16.dp))
                    .clickable {
                        val bal = parseDigitsToLong(balanceText)
                        val days = when (selectedPeriod) {
                            "Harian" -> 1
                            "Mingguan" -> 7
                            "Bulanan" -> 30
                            else -> customDaysText.toIntOrNull() ?: 0
                        }
                        if (bal <= 0L) {
                            errorMsg = "Masukkan saldo awal lebih dari Rp 0"
                            return@clickable
                        }
                        if (days <= 0) {
                            errorMsg = "Durasi hari minimal 1 hari"
                            return@clickable
                        }
                        val label = if (selectedPeriod == "Kustom") "Kustom ($days Hari)" else selectedPeriod
                        onContinue(label, days, bal)
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Pilih Kategori",
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = AvIcons.ArrowRight,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoriesScreen(
    initialSelected: List<CategoryItem>,
    onBack: () -> Unit,
    onContinue: (List<CategoryItem>) -> Unit
) {
    val colors = LocalAvColors.current
    var available by remember {
        val extras = initialSelected.filter { sel -> PresetData.PRESET_CATEGORIES.none { it.id == sel.id } }
        mutableStateOf(PresetData.PRESET_CATEGORIES + extras)
    }
    var selectedIds by remember {
        mutableStateOf(
            if (initialSelected.isNotEmpty()) initialSelected.map { it.id }.toSet()
            else setOf("cat_makan", "cat_kendaraan", "cat_kuota", "cat_pribadi")
        )
    }
    var customName by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Kebutuhan Anda",
                color = colors.textPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Pilih alokasi pengeluaran yang ingin dipantau.",
                color = colors.textSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(20.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                available.forEach { cat ->
                    val active = selectedIds.contains(cat.id)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) colors.pillAccentBg else colors.surface)
                            .border(
                                1.dp,
                                if (active) colors.pillAccentBg else colors.border,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                selectedIds = if (active) selectedIds - cat.id else selectedIds + cat.id
                                errorMsg = null
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AvIcons.forKey(cat.iconKey),
                            contentDescription = null,
                            tint = if (active) colors.pillAccentFg else colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = cat.name,
                            color = if (active) colors.pillAccentFg else colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border)
            )
            Spacer(Modifier.height(16.dp))

            Text(
                text = "Tambah Kategori Bebas",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    placeholder = { Text("Misal: Cicilan Motor / Jajan", color = colors.textMuted, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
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
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceHover)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                        .clickable {
                            val trimmed = customName.trim()
                            if (trimmed.isNotEmpty()) {
                                val newCat = CategoryItem(
                                    id = "custom_${UUID.randomUUID().toString().take(8)}",
                                    name = trimmed,
                                    iconKey = "tag",
                                    sortOrder = available.size
                                )
                                available = available + newCat
                                selectedIds = selectedIds + newCat.id
                                customName = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AvIcons.Plus,
                        contentDescription = "Tambah",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(8.dp))
                Text(text = errorMsg!!, color = colors.danger, fontSize = 12.sp)
            }

            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(16.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Kembali", color = colors.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceHover)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(16.dp))
                        .clickable {
                            val chosen = available.filter { selectedIds.contains(it.id) }
                            if (chosen.isEmpty()) {
                                errorMsg = "Pilih minimal 1 kategori pengeluaran"
                                return@clickable
                            }
                            onContinue(chosen)
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Lanjut ke Alokasi Dana", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AllocationScreen(
    totalBalance: Long,
    selectedCategories: List<CategoryItem>,
    onBack: () -> Unit,
    onFinish: (List<CategoryItem>) -> Unit
) {
    val colors = LocalAvColors.current
    var allocations by remember(selectedCategories, totalBalance) {
        val equalShare = if (selectedCategories.isNotEmpty()) totalBalance / selectedCategories.size else 0L
        val remainder = if (selectedCategories.isNotEmpty()) totalBalance - (equalShare * selectedCategories.size) else 0L
        mutableStateOf(
            selectedCategories.mapIndexed { idx, cat ->
                cat.id to (if (cat.allocated > 0L) cat.allocated else equalShare + if (idx == 0) remainder else 0L)
            }.toMap()
        )
    }

    val totalAllocated = allocations.values.sum()
    val remainingToAllocate = totalBalance - totalAllocated

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Alokasi Budget",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ketik nominal atau geser slider.",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "SISA ALOKASI",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = AvMoneyRepository.formatRupiah(remainingToAllocate),
                        color = if (remainingToAllocate < 0) colors.danger else colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                selectedCategories.forEach { cat ->
                    val currentVal = allocations[cat.id] ?: 0L
                    val othersSum = totalAllocated - currentVal
                    val maxAllowed = (totalBalance - othersSum).coerceAtLeast(0L)
                    val pct = if (totalBalance > 0) ((currentVal.toDouble() / totalBalance.toDouble()) * 100.0).toInt() else 0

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
                                    modifier = Modifier.size(16.dp)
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
                                text = "$pct%",
                                color = colors.textMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = currentVal.toFloat().coerceIn(0f, totalBalance.coerceAtLeast(1L).toFloat()),
                            onValueChange = { raw ->
                                // Smart cap: cannot exceed remaining unallocated balance
                                val capped = raw.roundToLong().coerceIn(0L, maxAllowed)
                                allocations = allocations + (cat.id to capped)
                            },
                            valueRange = 0f..totalBalance.coerceAtLeast(1L).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = colors.pillAccentBg,
                                activeTrackColor = colors.progressFill,
                                inactiveTrackColor = colors.borderStrong
                            )
                        )

                        OutlinedTextField(
                            value = if (currentVal == 0L) "" else formatNumberGrouping(currentVal.toString()),
                            onValueChange = { raw ->
                                val parsed = parseDigitsToLong(raw).coerceIn(0L, maxAllowed)
                                allocations = allocations + (cat.id to parsed)
                            },
                            prefix = { Text("Rp ", color = colors.textMuted, fontSize = 13.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.inputBg,
                                unfocusedContainerColor = colors.inputBg,
                                focusedBorderColor = colors.textSecondary,
                                unfocusedBorderColor = colors.border,
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(16.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Kembali", color = colors.textSecondary, fontSize = 14.sp)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.pillAccentBg)
                        .clickable {
                            val finalCats = selectedCategories.mapIndexed { idx, cat ->
                                cat.copy(
                                    allocated = allocations[cat.id] ?: 0L,
                                    sortOrder = idx
                                )
                            }
                            onFinish(finalCats)
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Mulai Manajemen",
                            color = colors.pillAccentFg,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = AvIcons.Check,
                            contentDescription = null,
                            tint = colors.pillAccentFg,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

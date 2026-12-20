package com.akane.avmoney.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.akane.avmoney.data.MerchantRule
import com.akane.avmoney.data.MonitoredApp
import com.akane.avmoney.ui.components.AvIcons
import com.akane.avmoney.ui.components.GlassPanel
import com.akane.avmoney.ui.theme.LocalAvColors

@Composable
fun SettingsScreen(
    isListenerEnabled: Boolean,
    hasPostNotifPermission: Boolean,
    monitoredApps: List<MonitoredApp>,
    merchantRules: List<MerchantRule>,
    onOpenNotificationAccess: () -> Unit,
    onRequestPostNotification: () -> Unit,
    onToggleApp: (packageName: String, enabled: Boolean) -> Unit,
    onAddCustomApp: (packageName: String, displayName: String) -> Unit,
    onDeleteMerchantRule: (merchantKey: String) -> Unit,
    onSimulateNotification: (appName: String, pkg: String, title: String, text: String) -> Unit
) {
    val colors = LocalAvColors.current
    var customPkg by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Android Permissions Card
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AvIcons.ShieldCheck,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Izin Auto-Tracker Android",
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))

            // Listener Access row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenNotificationAccess)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Akses Baca Notifikasi",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isListenerEnabled) "Aktif — membaca notifikasi transaksi otomatis" else "Belum aktif — tap untuk izinkan Av-Money",
                        color = if (isListenerEnabled) colors.success else colors.warning,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = if (isListenerEnabled) "Aktif" else "Buka",
                    color = if (isListenerEnabled) colors.success else colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            // Post Notification permission row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .clickable(onClick = onRequestPostNotification)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Izin Kirim Notifikasi Balik",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (hasPostNotifPermission) "Aktif — siap tanya kategori lewat notifikasi" else "Tap untuk izinkan notifikasi konfirmasi",
                        color = if (hasPostNotifPermission) colors.success else colors.warning,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = if (hasPostNotifPermission) "Aktif" else "Izinkan",
                    color = if (hasPostNotifPermission) colors.success else colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 2. Notification Simulator Card
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = AvIcons.Sparkles,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Simulator Uji Notifikasi",
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Uji langsung alur parser, auto-klasifikasi, Ruang Tunggu, dan notifikasi balik tanpa keluar uang.",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SimButton(
                    title = "Simulasi QRIS Kopi Kenangan (Rp 28.000)",
                    subtitle = "Livin' by Mandiri → Auto-tebak Makan/Minum + Ruang Tunggu",
                    onClick = {
                        onSimulateNotification(
                            "Livin' by Mandiri",
                            "id.bmri.livin",
                            "Pembayaran QRIS Berhasil",
                            "Pembayaran QRIS di Kopi Kenangan sebesar Rp 28.000 berhasil."
                        )
                    }
                )
                SimButton(
                    title = "Simulasi Top Up OVO (Rp 150.000)",
                    subtitle = "myBCA → Tidak menentu / Ambigu → Ruang Tunggu",
                    onClick = {
                        onSimulateNotification(
                            "myBCA",
                            "com.bca.mybca.omni.android",
                            "Top Up Berhasil",
                            "Top Up OVO sebesar Rp 150.000 telah berhasil dari rekening BCA."
                        )
                    }
                )
                SimButton(
                    title = "Simulasi Transfer BI-FAST (Rp 75.000)",
                    subtitle = "SeaBank → Transfer Ambigu → Ruang Tunggu",
                    onClick = {
                        onSimulateNotification(
                            "SeaBank",
                            "id.co.bankbkemobile.digitalbank",
                            "Transfer BI-FAST Berhasil",
                            "Berhasil transfer ke Warung Bu Siti sebesar Rp 75.000."
                        )
                    }
                )
                SimButton(
                    title = "Simulasi Pemasukan / Dana Masuk (Rp 250.000)",
                    subtitle = "BCA mobile → Dana Masuk → Pilih Kategori di Ruang Tunggu",
                    onClick = {
                        onSimulateNotification(
                            "BCA mobile",
                            "com.bca",
                            "Dana Masuk Berhasil",
                            "Dana masuk dari Transfer BCA sebesar Rp 250.000 telah diterima."
                        )
                    }
                )
            }
        }

        // 3. Learned Merchant Rules
        if (merchantRules.isNotEmpty()) {
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Aturan Merchant Tersimpan (${merchantRules.size})",
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    merchantRules.forEach { rule ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = rule.merchantKey,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "→ ${rule.categoryName}",
                                    color = colors.success,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = AvIcons.Trash,
                                contentDescription = "Hapus aturan",
                                tint = colors.textMuted,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { onDeleteMerchantRule(rule.merchantKey) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Monitored Bank & E-Wallet Apps
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Aplikasi Bank & E-Wallet Dipantau",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Hanya notifikasi dari aplikasi yang aktif di bawah ini yang dibaca secara lokal.",
                color = colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                monitoredApps.forEach { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.displayName,
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = app.packageName,
                                color = colors.textMuted,
                                fontSize = 10.sp
                            )
                        }
                        Switch(
                            checked = app.enabled,
                            onCheckedChange = { onToggleApp(app.packageName, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.pillAccentFg,
                                checkedTrackColor = colors.pillAccentBg
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Tambah Aplikasi Custom (Package Name)",
                color = colors.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                placeholder = { Text("Nama Aplikasi (mis. Bank Saqu)", color = colors.textMuted, fontSize = 12.sp) },
                singleLine = true,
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
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customPkg,
                    onValueChange = { customPkg = it },
                    placeholder = { Text("com.contoh.bank", color = colors.textMuted, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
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
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.pillAccentBg)
                        .clickable {
                            if (customPkg.isNotBlank()) {
                                onAddCustomApp(customPkg, customName)
                                customPkg = ""
                                customName = ""
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 15.dp)
                ) {
                    Text("Tambah", color = colors.pillAccentFg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SimButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalAvColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = subtitle,
            color = colors.textMuted,
            fontSize = 11.sp
        )
    }
}

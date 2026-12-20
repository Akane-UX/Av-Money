package com.akane.avmoney

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.akane.avmoney.data.AvMoneyRepository
import com.akane.avmoney.data.BudgetToastEvent
import com.akane.avmoney.data.CategoryItem
import com.akane.avmoney.data.ToastLevel
import com.akane.avmoney.service.PermissionUtils
import com.akane.avmoney.service.WaitingRoomNotifier
import com.akane.avmoney.ui.components.FloatingPillHeader
import com.akane.avmoney.ui.components.SonnerToastOverlay
import com.akane.avmoney.ui.screens.AllocationScreen
import com.akane.avmoney.ui.screens.CategoriesScreen
import com.akane.avmoney.ui.screens.DashboardScreen
import com.akane.avmoney.ui.screens.SettingsScreen
import com.akane.avmoney.ui.screens.SetupScreen
import com.akane.avmoney.ui.screens.WaitingRoomScreen
import com.akane.avmoney.ui.theme.AvMoneyTheme
import com.akane.avmoney.ui.theme.LocalAvColors
import kotlinx.coroutines.delay

private enum class AvScreen {
    SETUP,
    CATEGORIES,
    ALLOCATION,
    DASHBOARD,
    WAITING_ROOM,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private var openWaitingRoomSignal by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        handleIntent(intent)

        val repo = AvMoneyRepository.getInstance(applicationContext)

        setContent {
            val config by repo.budgetConfig.collectAsState()
            AvMoneyTheme(darkTheme = config.isDarkMode) {
                AvMoneyRoot(
                    repo = repo,
                    openWaitingRoomSignal = openWaitingRoomSignal,
                    onConsumeWaitingRoomSignal = { openWaitingRoomSignal = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(WaitingRoomNotifier.EXTRA_OPEN_WAITING_ROOM, false) == true) {
            openWaitingRoomSignal = true
        }
    }
}

@Composable
private fun AvMoneyRoot(
    repo: AvMoneyRepository,
    openWaitingRoomSignal: Boolean,
    onConsumeWaitingRoomSignal: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = LocalAvColors.current

    val config by repo.budgetConfig.collectAsState()
    val categories by repo.categories.collectAsState()
    val expenses by repo.expenses.collectAsState()
    val pendingList by repo.pendingTransactions.collectAsState()
    val merchantRules by repo.merchantRules.collectAsState()
    val monitoredApps by repo.monitoredApps.collectAsState()

    var currentScreen by remember(config.isConfigured) {
        mutableStateOf(if (config.isConfigured && categories.isNotEmpty()) AvScreen.DASHBOARD else AvScreen.SETUP)
    }

    // Draft onboarding state
    var draftPeriod by remember { mutableStateOf(config.period.ifBlank { "Bulanan" }) }
    var draftDays by remember { mutableStateOf(config.periodDays.coerceAtLeast(1)) }
    var draftBalance by remember { mutableStateOf(config.initialBalance) }
    var draftCategories by remember { mutableStateOf(categories) }

    var isListenerEnabled by remember { mutableStateOf(PermissionUtils.isNotificationListenerEnabled(context)) }
    var hasPostNotif by remember { mutableStateOf(PermissionUtils.hasPostNotificationPermission(context)) }
    var showResetDialog by remember { mutableStateOf(false) }
    var activeToast by remember { mutableStateOf<BudgetToastEvent?>(null) }

    val postNotifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPostNotif = granted
        repo.emitToast(
            if (granted) "Notifikasi interaktif diizinkan" else "Izin notifikasi ditolak",
            if (granted) ToastLevel.SUCCESS else ToastLevel.WARNING
        )
    }

    // Refresh permissions & DB when returning from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isListenerEnabled = PermissionUtils.isNotificationListenerEnabled(context)
                hasPostNotif = PermissionUtils.hasPostNotificationPermission(context)
                repo.refreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Deep-link from interactive notification -> open Waiting Room
    LaunchedEffect(openWaitingRoomSignal) {
        if (openWaitingRoomSignal) {
            currentScreen = AvScreen.WAITING_ROOM
            onConsumeWaitingRoomSignal()
        }
    }

    // Collect toast events
    LaunchedEffect(repo) {
        repo.toasts.collect { event ->
            activeToast = event
            delay(2800L)
            if (activeToast == event) activeToast = null
        }
    }

    val homeScreen = if (config.isConfigured && categories.isNotEmpty()) AvScreen.DASHBOARD else AvScreen.SETUP
    val subtitle = when (currentScreen) {
        AvScreen.WAITING_ROOM -> "Ruang Tunggu Transaksi"
        AvScreen.SETTINGS -> "Auto-Tracker & Simulator"
        else -> "Manajemen Pengeluaran"
    }

    fun triggerSimulation(appName: String, pkg: String, title: String, text: String) {
        val pending = repo.processIncomingNotification(
            packageName = pkg,
            appName = appName,
            title = title,
            text = text,
            bypassDuplicateCheck = true
        )
        if (pending != null) {
            WaitingRoomNotifier.notifyPending(context, pending)
            repo.emitToast("Notifikasi uji masuk ke Ruang Tunggu!", ToastLevel.SUCCESS)
        } else {
            repo.emitToast("Notifikasi uji diabaikan parser", ToastLevel.WARNING)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.base)
            .background(
                Brush.radialGradient(
                    colors = listOf(colors.radialTop, Color.Transparent),
                    center = Offset(500f, 0f),
                    radius = 1200f
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            FloatingPillHeader(
                subtitle = subtitle,
                pendingCount = pendingList.size,
                isDark = config.isDarkMode,
                showReset = currentScreen == AvScreen.DASHBOARD,
                showBack = currentScreen == AvScreen.WAITING_ROOM || currentScreen == AvScreen.SETTINGS,
                onBack = { currentScreen = homeScreen },
                onOpenWaitingRoom = {
                    currentScreen = if (currentScreen == AvScreen.WAITING_ROOM) homeScreen else AvScreen.WAITING_ROOM
                },
                onOpenSettings = {
                    currentScreen = if (currentScreen == AvScreen.SETTINGS) homeScreen else AvScreen.SETTINGS
                },
                onToggleTheme = { repo.toggleDarkMode() },
                onResetClick = { showResetDialog = true }
            )

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 18 })
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "AvScreenTransition",
                modifier = Modifier.weight(1f)
            ) { screen ->
                when (screen) {
                    AvScreen.SETUP -> SetupScreen(
                        initialPeriod = draftPeriod,
                        initialDays = draftDays,
                        initialBalance = draftBalance,
                        onContinue = { period, days, balance ->
                            draftPeriod = period
                            draftDays = days
                            draftBalance = balance
                            currentScreen = AvScreen.CATEGORIES
                        }
                    )

                    AvScreen.CATEGORIES -> CategoriesScreen(
                        initialSelected = draftCategories,
                        onBack = { currentScreen = AvScreen.SETUP },
                        onContinue = { chosen ->
                            draftCategories = chosen
                            currentScreen = AvScreen.ALLOCATION
                        }
                    )

                    AvScreen.ALLOCATION -> AllocationScreen(
                        totalBalance = draftBalance,
                        selectedCategories = draftCategories,
                        onBack = { currentScreen = AvScreen.CATEGORIES },
                        onFinish = { allocatedCats ->
                            repo.saveSetupAndAllocations(
                                period = draftPeriod,
                                periodDays = draftDays,
                                startDate = "",
                                endDate = "",
                                initialBalance = draftBalance,
                                categories = allocatedCats
                            )
                            currentScreen = AvScreen.DASHBOARD
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPostNotif) {
                                postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )

                    AvScreen.DASHBOARD -> DashboardScreen(
                        config = config,
                        categories = categories,
                        expenses = expenses,
                        pendingTransactions = pendingList,
                        isListenerEnabled = isListenerEnabled,
                        onOpenWaitingRoom = { currentScreen = AvScreen.WAITING_ROOM },
                        onOpenNotificationAccess = { PermissionUtils.openNotificationListenerSettings(context) },
                        onAddTransaction = { catId, amount, note, entryType ->
                            repo.addManualTransaction(catId, amount, note, entryType)
                        },
                        onDeleteExpense = { id -> repo.deleteExpense(id) }
                    )

                    AvScreen.WAITING_ROOM -> WaitingRoomScreen(
                        pendingList = pendingList,
                        categories = categories,
                        expenses = expenses,
                        totalRemaining = repo.getTotalRemaining(config, expenses).coerceAtLeast(0L),
                        onConfirm = { pendingId, catId, note, remember, entryType ->
                            val ok = repo.confirmPendingTransaction(
                                pendingId = pendingId,
                                categoryId = catId,
                                customNote = note,
                                rememberMerchant = remember,
                                entryType = entryType
                            )
                            if (ok) {
                                WaitingRoomNotifier.cancel(context, pendingId)
                            }
                            ok
                        },
                        onDismiss = { pendingId ->
                            repo.dismissPendingTransaction(pendingId)
                            WaitingRoomNotifier.cancel(context, pendingId)
                        },
                        onSimulateQrisFood = {
                            triggerSimulation(
                                "Livin' by Mandiri",
                                "id.bmri.livin",
                                "Pembayaran QRIS Berhasil",
                                "Pembayaran QRIS di Kopi Kenangan sebesar Rp 28.000 berhasil."
                            )
                        },
                        onSimulateTopUp = {
                            triggerSimulation(
                                "myBCA",
                                "com.bca.mybca.omni.android",
                                "Top Up Berhasil",
                                "Top Up OVO sebesar Rp 150.000 telah berhasil dari rekening BCA."
                            )
                        },
                        onSimulateIncome = {
                            triggerSimulation(
                                "BCA mobile",
                                "com.bca",
                                "Dana Masuk Berhasil",
                                "Dana masuk dari Transfer BCA sebesar Rp 250.000 telah diterima."
                            )
                        }
                    )

                    AvScreen.SETTINGS -> SettingsScreen(
                        isListenerEnabled = isListenerEnabled,
                        hasPostNotifPermission = hasPostNotif,
                        monitoredApps = monitoredApps,
                        merchantRules = merchantRules,
                        onOpenNotificationAccess = { PermissionUtils.openNotificationListenerSettings(context) },
                        onRequestPostNotification = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onToggleApp = { pkg, enabled -> repo.toggleMonitoredApp(pkg, enabled) },
                        onAddCustomApp = { pkg, name -> repo.addCustomMonitoredApp(pkg, name) },
                        onDeleteMerchantRule = { key -> repo.deleteMerchantRule(key) },
                        onSimulateNotification = { appName, pkg, title, text ->
                            triggerSimulation(appName, pkg, title, text)
                        }
                    )
                }
            }
        }

        // Floating Sonner-style Toast
        SonnerToastOverlay(
            toast = activeToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 18.dp)
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Reset Periode Anggaran?") },
            text = { Text("Semua kategori alokasi dan riwayat pengeluaran periode ini akan di-reset. Aturan merchant & Ruang Tunggu tetap aman.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    repo.resetBudgetSession()
                    draftBalance = 0L
                    draftCategories = emptyList()
                    currentScreen = AvScreen.SETUP
                }) {
                    Text("Ya, Reset", color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }
}

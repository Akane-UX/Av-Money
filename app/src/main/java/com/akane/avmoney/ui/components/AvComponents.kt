package com.akane.avmoney.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akane.avmoney.data.BudgetToastEvent
import com.akane.avmoney.data.ToastLevel
import com.akane.avmoney.ui.theme.LocalAvColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAvColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(colors.glassBg)
            .border(1.dp, colors.border, RoundedCornerShape(cornerRadius))
            .padding(padding),
        content = content
    )
}

@Composable
fun FloatingPillHeader(
    subtitle: String,
    pendingCount: Int,
    isDark: Boolean,
    showReset: Boolean,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onOpenWaitingRoom: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    onResetClick: () -> Unit
) {
    val colors = LocalAvColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(colors.glassBg)
            .border(1.dp, colors.border, CircleShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            if (showBack) {
                HeaderIconButton(
                    icon = AvIcons.ChevronLeft,
                    contentDescription = "Kembali",
                    onClick = onBack
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.pillAccentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AvIcons.Wallet,
                        contentDescription = null,
                        tint = colors.pillAccentFg,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = "Av-Money",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Waiting Room button with live counter badge
            Box {
                HeaderIconButton(
                    icon = AvIcons.Inbox,
                    contentDescription = "Ruang Tunggu",
                    onClick = onOpenWaitingRoom,
                    highlighted = pendingCount > 0
                )
                if (pendingCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(colors.warning),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (pendingCount > 9) "9+" else pendingCount.toString(),
                            color = Color.Black,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HeaderIconButton(
                icon = AvIcons.Settings,
                contentDescription = "Pengaturan",
                onClick = onOpenSettings
            )

            HeaderIconButton(
                icon = if (isDark) AvIcons.Moon else AvIcons.Sun,
                contentDescription = "Ganti Tema",
                onClick = onToggleTheme
            )

            if (showReset) {
                HeaderIconButton(
                    icon = AvIcons.RotateCcw,
                    contentDescription = "Reset",
                    onClick = onResetClick
                )
            }
        }
    }
}

@Composable
fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    val colors = LocalAvColors.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (highlighted) colors.surfaceHover else colors.surface)
            .border(
                1.dp,
                if (highlighted) colors.warning.copy(alpha = 0.6f) else colors.border,
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) colors.warning else colors.textSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
fun SonnerToastOverlay(
    toast: BudgetToastEvent?,
    modifier: Modifier = Modifier
) {
    val colors = LocalAvColors.current
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        if (toast != null) {
            val dotColor = when (toast.level) {
                ToastLevel.SUCCESS -> colors.success
                ToastLevel.WARNING -> colors.warning
                ToastLevel.ERROR -> colors.danger
                ToastLevel.INFO -> colors.textSecondary
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = toast.message,
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

fun formatTimestampShort(ts: Long): String {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))
    return sdf.format(Date(ts))
}

fun parseDigitsToLong(input: String): Long {
    val digits = input.filter { it.isDigit() }
    return digits.toLongOrNull() ?: 0L
}

fun formatNumberGrouping(digitsOnly: String): String {
    val clean = digitsOnly.filter { it.isDigit() }
    if (clean.isEmpty()) return ""
    val num = clean.toLongOrNull() ?: return clean
    return java.text.NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(num)
}

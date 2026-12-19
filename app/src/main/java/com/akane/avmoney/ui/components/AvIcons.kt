package com.akane.avmoney.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AvIcons {

    private fun lucideIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(block: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    val Wallet: ImageVector by lazy {
        lucideIcon("Wallet") {
            strokePath {
                moveTo(19f, 7f); verticalLineTo(4f); arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                horizontalLineTo(5f); arcToRelative(2f, 2f, 0f, false, false, 0f, 4f)
                horizontalLineTo(20f); arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                verticalLineTo(12f); horizontalLineTo(18f); arcToRelative(2f, 2f, 0f, false, false, 0f, 4f)
                horizontalLineTo(21f); verticalLineTo(14f)
            }
            strokePath {
                moveTo(3f, 5f); verticalLineTo(19f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineTo(20f); arcToRelative(1f, 1f, 0f, false, false, 1f, -1f); verticalLineTo(16f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        lucideIcon("Sun") {
            strokePath {
                moveTo(12f, 8f); arcToRelative(4f, 4f, 0f, true, false, 0f, 8f)
                arcToRelative(4f, 4f, 0f, true, false, 0f, -8f)
            }
            strokePath {
                moveTo(12f, 2f); verticalLineTo(4f)
                moveTo(12f, 20f); verticalLineTo(22f)
                moveTo(4.93f, 4.93f); lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f); lineTo(19.07f, 19.07f)
                moveTo(2f, 12f); horizontalLineTo(4f)
                moveTo(20f, 12f); horizontalLineTo(22f)
                moveTo(6.34f, 17.66f); lineTo(4.93f, 19.07f)
                moveTo(19.07f, 4.93f); lineTo(17.66f, 6.34f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        lucideIcon("Moon") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(6f, 6f, 0f, false, false, 9f, 9f)
                arcToRelative(9f, 9f, 0f, true, true, -9f, -9f)
                close()
            }
        }
    }

    val RotateCcw: ImageVector by lazy {
        lucideIcon("RotateCcw") {
            strokePath {
                moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                lineTo(3f, 8f)
            }
            strokePath {
                moveTo(3f, 3f); verticalLineTo(8f); horizontalLineTo(8f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        lucideIcon("Bell") {
            strokePath {
                moveTo(6f, 8f); arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)
                curveToRelative(0f, 7f, 3f, 9f, 3f, 9f); horizontalLineTo(3f)
                reflectiveCurveToRelative(3f, -2f, 3f, -9f)
            }
            strokePath {
                moveTo(10.3f, 21f); arcToRelative(1.94f, 1.94f, 0f, false, false, 3.4f, 0f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        lucideIcon("Settings") {
            strokePath {
                moveTo(12f, 9f); arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f)
            }
            strokePath {
                moveTo(19.4f, 15f); arcToRelative(1.65f, 1.65f, 0f, false, false, 0.33f, 1.82f)
                lineToRelative(0.06f, 0.06f); arcToRelative(2f, 2f, 0f, false, true, -2.83f, 2.83f)
                lineToRelative(-0.06f, -0.06f); arcToRelative(1.65f, 1.65f, 0f, false, false, -1.82f, -0.33f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -1f, 1.51f); verticalLineTo(21f)
                arcToRelative(2f, 2f, 0f, false, true, -4f, 0f); verticalLineTo(20.91f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -1f, -1.51f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -1.82f, 0.33f)
                lineToRelative(-0.06f, 0.06f); arcToRelative(2f, 2f, 0f, false, true, -2.83f, -2.83f)
                lineToRelative(0.06f, -0.06f); arcToRelative(1.65f, 1.65f, 0f, false, false, 0.33f, -1.82f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -1.51f, -1f); horizontalLineTo(3f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, -4f); horizontalLineTo(3.09f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, 1.51f, -1f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -0.33f, -1.82f)
                lineToRelative(-0.06f, -0.06f); arcToRelative(2f, 2f, 0f, false, true, 2.83f, -2.83f)
                lineToRelative(0.06f, 0.06f); arcToRelative(1.65f, 1.65f, 0f, false, false, 1.82f, 0.33f)
                horizontalLineTo(9f); arcToRelative(1.65f, 1.65f, 0f, false, false, 1f, -1.51f); verticalLineTo(3f)
                arcToRelative(2f, 2f, 0f, false, true, 4f, 0f); verticalLineTo(3.09f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, 1f, 1.51f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, 1.82f, -0.33f)
                lineToRelative(0.06f, -0.06f); arcToRelative(2f, 2f, 0f, false, true, 2.83f, 2.83f)
                lineToRelative(-0.06f, 0.06f); arcToRelative(1.65f, 1.65f, 0f, false, false, -0.33f, 1.82f)
                verticalLineTo(9f); arcToRelative(1.65f, 1.65f, 0f, false, false, 1.51f, 1f); horizontalLineTo(21f)
                arcToRelative(2f, 2f, 0f, false, true, 0f, 4f); horizontalLineTo(20.91f)
                arcToRelative(1.65f, 1.65f, 0f, false, false, -1.51f, 1f); close()
            }
        }
    }

    val Check: ImageVector by lazy {
        lucideIcon("Check") {
            strokePath { moveTo(20f, 6f); lineTo(9f, 17f); lineTo(4f, 12f) }
        }
    }

    val Close: ImageVector by lazy {
        lucideIcon("Close") {
            strokePath { moveTo(18f, 6f); lineTo(6f, 18f); moveTo(6f, 6f); lineTo(18f, 18f) }
        }
    }

    val Plus: ImageVector by lazy {
        lucideIcon("Plus") {
            strokePath { moveTo(12f, 5f); verticalLineTo(19f); moveTo(5f, 12f); horizontalLineTo(19f) }
        }
    }

    val ArrowRight: ImageVector by lazy {
        lucideIcon("ArrowRight") {
            strokePath { moveTo(5f, 12f); horizontalLineTo(19f); moveTo(12f, 5f); lineTo(19f, 12f); lineTo(12f, 19f) }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        lucideIcon("ChevronLeft") {
            strokePath { moveTo(15f, 18f); lineTo(9f, 12f); lineTo(15f, 6f) }
        }
    }

    val Trash: ImageVector by lazy {
        lucideIcon("Trash") {
            strokePath {
                moveTo(3f, 6f); horizontalLineTo(21f)
                moveTo(19f, 6f); verticalLineTo(20f); arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                horizontalLineTo(7f); arcToRelative(2f, 2f, 0f, false, true, -2f, -2f); verticalLineTo(6f)
                moveTo(8f, 6f); verticalLineTo(4f); arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                horizontalLineTo(14f); arcToRelative(2f, 2f, 0f, false, true, 2f, 2f); verticalLineTo(6f)
            }
        }
    }

    val LayoutGrid: ImageVector by lazy {
        lucideIcon("LayoutGrid") {
            strokePath {
                moveTo(3f, 3f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(3f); close()
                moveTo(14f, 3f); horizontalLineTo(21f); verticalLineTo(10f); horizontalLineTo(14f); close()
                moveTo(14f, 14f); horizontalLineTo(21f); verticalLineTo(21f); horizontalLineTo(14f); close()
                moveTo(3f, 14f); horizontalLineTo(10f); verticalLineTo(21f); horizontalLineTo(3f); close()
            }
        }
    }

    val History: ImageVector by lazy {
        lucideIcon("History") {
            strokePath {
                moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f); lineTo(3f, 8f)
                moveTo(3f, 3f); verticalLineTo(8f); horizontalLineTo(8f)
                moveTo(12f, 7f); verticalLineTo(12f); lineTo(16f, 14f)
            }
        }
    }

    val Inbox: ImageVector by lazy {
        lucideIcon("Inbox") {
            strokePath {
                moveTo(22f, 12f); horizontalLineTo(16f); lineTo(14f, 15f); horizontalLineTo(10f)
                lineTo(8f, 12f); horizontalLineTo(2f)
                moveTo(5.45f, 5.11f); lineTo(2f, 12f); verticalLineTo(18f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f); horizontalLineTo(20f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(12f)
                lineTo(18.55f, 5.11f); arcToRelative(2f, 2f, 0f, false, false, -1.79f, -1.11f)
                horizontalLineTo(7.24f); arcToRelative(2f, 2f, 0f, false, false, -1.79f, 1.11f); close()
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        lucideIcon("Sparkles") {
            strokePath {
                moveTo(12f, 3f); lineTo(14.5f, 9.5f); lineTo(21f, 12f)
                lineTo(14.5f, 14.5f); lineTo(12f, 21f); lineTo(9.5f, 14.5f)
                lineTo(3f, 12f); lineTo(9.5f, 9.5f); close()
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        lucideIcon("ShieldCheck") {
            strokePath {
                moveTo(12f, 22f); curveToRelative(0f, 0f, 8f, -4f, 8f, -10f); verticalLineTo(5f)
                lineTo(12f, 2f); lineTo(4f, 5f); verticalLineTo(12f); curveToRelative(0f, 6f, 8f, 10f, 8f, 10f); close()
                moveTo(9f, 12f); lineTo(11f, 14f); lineTo(15f, 10f)
            }
        }
    }

    // Category icons
    val Zap: ImageVector by lazy {
        lucideIcon("Zap") {
            strokePath { moveTo(13f, 2f); lineTo(3f, 14f); horizontalLineTo(12f); lineTo(11f, 22f); lineTo(21f, 10f); horizontalLineTo(12f); close() }
        }
    }

    val Wifi: ImageVector by lazy {
        lucideIcon("Wifi") {
            strokePath {
                moveTo(5f, 12.55f); arcToRelative(11f, 11f, 0f, false, true, 14.08f, 0f)
                moveTo(8.53f, 16.11f); arcToRelative(6f, 6f, 0f, false, true, 6.95f, 0f)
                moveTo(12f, 20f); horizontalLineTo(12.01f)
            }
        }
    }

    val Coffee: ImageVector by lazy {
        lucideIcon("Coffee") {
            strokePath {
                moveTo(17f, 8f); horizontalLineTo(18f); arcToRelative(4f, 4f, 0f, false, true, 0f, 8f); horizontalLineTo(17f)
                moveTo(3f, 8f); horizontalLineTo(17f); verticalLineTo(17f); arcToRelative(4f, 4f, 0f, false, true, -4f, 4f)
                horizontalLineTo(7f); arcToRelative(4f, 4f, 0f, false, true, -4f, -4f); close()
                moveTo(6f, 2f); verticalLineTo(4f); moveTo(10f, 2f); verticalLineTo(4f); moveTo(14f, 2f); verticalLineTo(4f)
            }
        }
    }

    val ShoppingBag: ImageVector by lazy {
        lucideIcon("ShoppingBag") {
            strokePath {
                moveTo(6f, 2f); lineTo(3f, 6f); verticalLineTo(20f); arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineTo(19f); arcToRelative(2f, 2f, 0f, false, false, 2f, -2f); verticalLineTo(6f); lineTo(18f, 2f); close()
                moveTo(3f, 6f); horizontalLineTo(21f)
                moveTo(16f, 10f); arcToRelative(4f, 4f, 0f, false, true, -8f, 0f)
            }
        }
    }

    val Car: ImageVector by lazy {
        lucideIcon("Car") {
            strokePath {
                moveTo(19f, 17f); horizontalLineTo(21f); verticalLineTo(12f); lineTo(19f, 7f)
                horizontalLineTo(5f); lineTo(3f, 12f); verticalLineTo(17f); horizontalLineTo(5f)
                moveTo(7f, 17f); horizontalLineTo(17f)
                moveTo(7f, 17f); arcToRelative(2f, 2f, 0f, true, false, 0f, 4f); arcToRelative(2f, 2f, 0f, true, false, 0f, -4f)
                moveTo(17f, 17f); arcToRelative(2f, 2f, 0f, true, false, 0f, 4f); arcToRelative(2f, 2f, 0f, true, false, 0f, -4f)
            }
        }
    }

    val PiggyBank: ImageVector by lazy {
        lucideIcon("PiggyBank") {
            strokePath {
                moveTo(19f, 5f); curveToRelative(-1.5f, 0f, -2.8f, 1.4f, -3f, 2f)
                curveToRelative(-3.5f, -1.5f, -11f, -0.3f, -11f, 5f)
                curveToRelative(0f, 1.8f, 0f, 3f, 2f, 4.5f); verticalLineTo(20f); horizontalLineTo(11f); verticalLineTo(18f)
                horizontalLineTo(14f); verticalLineTo(20f); horizontalLineTo(18f); verticalLineTo(16f)
                curveToRelative(1f, -0.5f, 1.7f, -1f, 2f, -2f); horizontalLineTo(22f); verticalLineTo(10f); horizontalLineTo(20f)
                curveToRelative(0f, -1f, -0.5f, -1.5f, -1f, -2f); verticalLineTo(5f); close()
            }
        }
    }

    val Gamepad: ImageVector by lazy {
        lucideIcon("Gamepad") {
            strokePath {
                moveTo(6f, 11f); horizontalLineTo(10f); moveTo(8f, 9f); verticalLineTo(13f)
                moveTo(15f, 12f); horizontalLineTo(15.01f); moveTo(18f, 10f); horizontalLineTo(18.01f)
                moveTo(6f, 6f); horizontalLineTo(18f); arcToRelative(4f, 4f, 0f, false, true, 4f, 4f)
                verticalLineTo(14f); arcToRelative(4f, 4f, 0f, false, true, -4f, 4f); horizontalLineTo(6f)
                arcToRelative(4f, 4f, 0f, false, true, -4f, -4f); verticalLineTo(10f)
                arcToRelative(4f, 4f, 0f, false, true, 4f, -4f); close()
            }
        }
    }

    val Tag: ImageVector by lazy {
        lucideIcon("Tag") {
            strokePath {
                moveTo(12f, 2f); horizontalLineTo(2f); verticalLineTo(12f); lineTo(11.29f, 21.29f)
                arcToRelative(2.41f, 2.41f, 0f, false, false, 3.42f, 0f); lineTo(21.29f, 14.71f)
                arcToRelative(2.41f, 2.41f, 0f, false, false, 0f, -3.42f); close()
                moveTo(7f, 7f); horizontalLineTo(7.01f)
            }
        }
    }

    fun forKey(key: String): ImageVector = when (key) {
        "zap" -> Zap
        "wifi" -> Wifi
        "coffee" -> Coffee
        "shopping-bag" -> ShoppingBag
        "car" -> Car
        "piggy-bank" -> PiggyBank
        "gamepad-2" -> Gamepad
        else -> Tag
    }
}

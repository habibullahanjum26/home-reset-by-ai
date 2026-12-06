package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight, lazily allocated Material-style 24dp vector icons.
 * Replaces the ~14 MB material-icons-extended DEX dependency so low-RAM
 * and low-storage Android devices launch quickly and use minimal storage.
 */
object AppIcons {

    private inline fun icon24(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private val fill = SolidColor(Color.Black)

    val AutoStoriesFilled: ImageVector by lazy {
        icon24("AutoStoriesFilled") {
            path(fill = fill) {
                moveTo(21f, 5f)
                curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
                curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
                curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
                curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
                verticalLineTo(20.65f)
                curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
                curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
                curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
                curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
                curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
                curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
                verticalLineTo(6f)
                curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
                close()
                moveTo(21f, 18.5f)
                curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
                curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
                verticalLineTo(8f)
                curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
                curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f)
                verticalLineTo(18.5f)
                close()
            }
        }
    }

    val AutoStoriesOutlined: ImageVector by lazy {
        icon24("AutoStoriesOutlined") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 6.5f)
                curveTo(10.5f, 5.4f, 8.5f, 5f, 6.5f, 5f)
                curveTo(4.8f, 5f, 3.2f, 5.3f, 2f, 6f)
                verticalLineTo(19.5f)
                curveTo(3.2f, 18.8f, 4.8f, 18.5f, 6.5f, 18.5f)
                curveTo(8.5f, 18.5f, 10.5f, 19f, 12f, 20f)
                curveTo(13.5f, 19f, 15.5f, 18.5f, 17.5f, 18.5f)
                curveTo(19.2f, 18.5f, 20.8f, 18.8f, 22f, 19.5f)
                verticalLineTo(6f)
                curveTo(20.8f, 5.3f, 19.2f, 5f, 17.5f, 5f)
                curveTo(15.5f, 5f, 13.5f, 5.4f, 12f, 6.5f)
                close()
                moveTo(12f, 6.5f)
                verticalLineTo(20f)
            }
        }
    }

    val SpaFilled: ImageVector by lazy {
        icon24("SpaFilled") {
            path(fill = fill) {
                moveTo(12f, 3f)
                curveTo(9.8f, 6.2f, 9f, 9.2f, 10.2f, 12.2f)
                curveTo(7.4f, 10.4f, 4.6f, 10.2f, 2.5f, 11.4f)
                curveTo(3.6f, 15.8f, 7.2f, 19f, 12f, 19f)
                curveTo(16.8f, 19f, 20.4f, 15.8f, 21.5f, 11.4f)
                curveTo(19.4f, 10.2f, 16.6f, 10.4f, 13.8f, 12.2f)
                curveTo(15f, 9.2f, 14.2f, 6.2f, 12f, 3f)
                close()
            }
        }
    }

    val SpaOutlined: ImageVector by lazy {
        icon24("SpaOutlined") {
            path(
                stroke = fill,
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f)
                curveTo(10f, 6.8f, 9.5f, 9.8f, 12f, 14f)
                curveTo(14.5f, 9.8f, 14f, 6.8f, 12f, 4f)
                close()
                moveTo(12f, 18.5f)
                curveTo(7.5f, 18.5f, 4.2f, 15.6f, 3.2f, 11.5f)
                curveTo(6.2f, 10.5f, 9.4f, 12.2f, 12f, 16.2f)
                curveTo(14.6f, 12.2f, 17.8f, 10.5f, 20.8f, 11.5f)
                curveTo(19.8f, 15.6f, 16.5f, 18.5f, 12f, 18.5f)
                close()
            }
        }
    }

    val InsightsFilled: ImageVector by lazy {
        icon24("InsightsFilled") {
            path(fill = fill) {
                moveTo(21f, 8f)
                curveTo(19.55f, 8f, 18.74f, 9.44f, 19.07f, 10.51f)
                lineTo(15.52f, 14.07f)
                curveTo(15.22f, 13.98f, 14.78f, 13.98f, 14.48f, 14.07f)
                lineTo(11.93f, 11.52f)
                curveTo(12.27f, 10.45f, 11.46f, 9f, 10f, 9f)
                curveTo(8.55f, 9f, 7.73f, 10.44f, 8.07f, 11.52f)
                lineTo(3.51f, 16.07f)
                curveTo(2.44f, 15.74f, 1f, 16.55f, 1f, 18f)
                curveTo(1f, 19.1f, 1.9f, 20f, 3f, 20f)
                curveTo(4.45f, 20f, 5.26f, 18.56f, 4.93f, 17.49f)
                lineTo(9.48f, 12.93f)
                curveTo(9.78f, 13.02f, 10.22f, 13.02f, 10.52f, 12.93f)
                lineTo(13.07f, 15.48f)
                curveTo(12.73f, 16.55f, 13.54f, 18f, 15f, 18f)
                curveTo(16.45f, 18f, 17.27f, 16.56f, 16.93f, 15.48f)
                lineTo(20.49f, 11.93f)
                curveTo(21.56f, 12.26f, 23f, 11.45f, 23f, 10f)
                curveTo(23f, 8.9f, 22.1f, 8f, 21f, 8f)
                close()
                moveTo(15f, 9f)
                lineTo(15.94f, 6.93f)
                lineTo(18f, 6f)
                lineTo(15.94f, 5.07f)
                lineTo(15f, 3f)
                lineTo(14.08f, 5.07f)
                lineTo(12f, 6f)
                lineTo(14.08f, 6.93f)
                close()
            }
        }
    }

    val InsightsOutlined: ImageVector by lazy {
        icon24("InsightsOutlined") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 18f)
                lineTo(9.5f, 11.5f)
                lineTo(14.5f, 16f)
                lineTo(21f, 9.5f)
            }
            path(fill = fill) {
                moveTo(15.5f, 8.5f)
                lineTo(16.3f, 6.7f)
                lineTo(18f, 6f)
                lineTo(16.3f, 5.3f)
                lineTo(15.5f, 3.5f)
                lineTo(14.7f, 5.3f)
                lineTo(13f, 6f)
                lineTo(14.7f, 6.7f)
                close()
            }
        }
    }

    val BrightnessAuto: ImageVector by lazy {
        icon24("BrightnessAuto") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(14.8f, 5.8f)
                horizontalLineTo(18.2f)
                verticalLineTo(9.2f)
                lineTo(21f, 12f)
                lineTo(18.2f, 14.8f)
                verticalLineTo(18.2f)
                horizontalLineTo(14.8f)
                lineTo(12f, 21f)
                lineTo(9.2f, 18.2f)
                horizontalLineTo(5.8f)
                verticalLineTo(14.8f)
                lineTo(3f, 12f)
                lineTo(5.8f, 9.2f)
                verticalLineTo(5.8f)
                horizontalLineTo(9.2f)
                close()
                moveTo(9.5f, 15.5f)
                lineTo(12f, 8.5f)
                lineTo(14.5f, 15.5f)
                moveTo(10.4f, 13.4f)
                horizontalLineTo(13.6f)
            }
        }
    }

    val LightMode: ImageVector by lazy {
        icon24("LightMode") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 7.5f)
                arcTo(4.5f, 4.5f, 0f, true, false, 12f, 16.5f)
                arcTo(4.5f, 4.5f, 0f, true, false, 12f, 7.5f)
                moveTo(12f, 2.5f); verticalLineTo(4.5f)
                moveTo(12f, 19.5f); verticalLineTo(21.5f)
                moveTo(2.5f, 12f); horizontalLineTo(4.5f)
                moveTo(19.5f, 12f); horizontalLineTo(21.5f)
                moveTo(5.3f, 5.3f); lineTo(6.7f, 6.7f)
                moveTo(17.3f, 17.3f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(17.3f, 6.7f)
                moveTo(6.7f, 17.3f); lineTo(5.3f, 18.7f)
            }
        }
    }

    val DarkMode: ImageVector by lazy {
        icon24("DarkMode") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.5f, 14.5f)
                arcTo(7.5f, 7.5f, 0f, true, true, 9.5f, 4.5f)
                arcTo(6f, 6f, 0f, false, false, 19.5f, 14.5f)
                close()
            }
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        icon24("BookmarkFilled") {
            path(fill = fill) {
                moveTo(17f, 3f)
                horizontalLineTo(7f)
                curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                verticalLineTo(21f)
                lineTo(12f, 18f)
                lineTo(19f, 21f)
                verticalLineTo(5f)
                curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f)
                close()
            }
        }
    }

    val BookmarkBorder: ImageVector by lazy {
        icon24("BookmarkBorder") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17f, 4f)
                horizontalLineTo(7f)
                curveTo(6.45f, 4f, 6f, 4.45f, 6f, 5f)
                verticalLineTo(20f)
                lineTo(12f, 17.2f)
                lineTo(18f, 20f)
                verticalLineTo(5f)
                curveTo(18f, 4.45f, 17.55f, 4f, 17f, 4f)
                close()
            }
        }
    }

    val BookmarkAdd: ImageVector by lazy {
        icon24("BookmarkAdd") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 4f)
                horizontalLineTo(7f)
                curveTo(6.45f, 4f, 6f, 4.45f, 6f, 5f)
                verticalLineTo(20f)
                lineTo(12f, 17.2f)
                lineTo(18f, 20f)
                verticalLineTo(11.5f)
                moveTo(18f, 4f); verticalLineTo(9f)
                moveTo(15.5f, 6.5f); horizontalLineTo(20.5f)
            }
        }
    }

    val BookmarkRemove: ImageVector by lazy {
        icon24("BookmarkRemove") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13f, 4f)
                horizontalLineTo(7f)
                curveTo(6.45f, 4f, 6f, 4.45f, 6f, 5f)
                verticalLineTo(20f)
                lineTo(12f, 17.2f)
                lineTo(18f, 20f)
                verticalLineTo(11.5f)
                moveTo(15.5f, 6.5f); horizontalLineTo(20.5f)
            }
        }
    }

    val FormatSize: ImageVector by lazy {
        icon24("FormatSize") {
            path(fill = fill) {
                moveTo(9f, 4f); verticalLineTo(7f); horizontalLineTo(14f); verticalLineTo(19f)
                horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(22f); verticalLineTo(4f)
                horizontalLineTo(9f); close()
                moveTo(3f, 12f); horizontalLineTo(6f); verticalLineTo(19f); horizontalLineTo(9f)
                verticalLineTo(12f); horizontalLineTo(12f); verticalLineTo(9f); horizontalLineTo(3f)
                verticalLineTo(12f); close()
            }
        }
    }

    val Tune: ImageVector by lazy {
        icon24("Tune") {
            path(fill = fill) {
                moveTo(3f, 17f); verticalLineTo(19f); horizontalLineTo(9f); verticalLineTo(17f); horizontalLineTo(3f); close()
                moveTo(3f, 5f); verticalLineTo(7f); horizontalLineTo(13f); verticalLineTo(5f); horizontalLineTo(3f); close()
                moveTo(13f, 21f); verticalLineTo(19f); horizontalLineTo(21f); verticalLineTo(17f); horizontalLineTo(13f)
                verticalLineTo(15f); horizontalLineTo(11f); verticalLineTo(21f); horizontalLineTo(13f); close()
                moveTo(7f, 9f); verticalLineTo(11f); horizontalLineTo(3f); verticalLineTo(13f); horizontalLineTo(7f)
                verticalLineTo(15f); horizontalLineTo(9f); verticalLineTo(9f); horizontalLineTo(7f); close()
                moveTo(21f, 13f); verticalLineTo(11f); horizontalLineTo(11f); verticalLineTo(13f); horizontalLineTo(21f); close()
                moveTo(15f, 9f); horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(21f); verticalLineTo(5f)
                horizontalLineTo(17f); verticalLineTo(3f); horizontalLineTo(15f); verticalLineTo(9f); close()
            }
        }
    }

    val VerifiedUser: ImageVector by lazy {
        icon24("VerifiedUser") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(4.5f, 6.2f)
                verticalLineTo(11.5f)
                curveTo(4.5f, 16.2f, 7.7f, 20.1f, 12f, 21.5f)
                curveTo(16.3f, 20.1f, 19.5f, 16.2f, 19.5f, 11.5f)
                verticalLineTo(6.2f)
                close()
                moveTo(9f, 12.2f)
                lineTo(11f, 14.2f)
                lineTo(15.2f, 10f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        icon24("Timer") {
            path(
                stroke = fill,
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 2.5f); horizontalLineTo(15f)
                moveTo(12f, 6f)
                arcTo(7.5f, 7.5f, 0f, true, false, 12f, 21f)
                arcTo(7.5f, 7.5f, 0f, true, false, 12f, 6f)
                moveTo(12f, 13.5f); lineTo(12f, 9.5f)
                moveTo(17.5f, 7.2f); lineTo(19f, 5.7f)
            }
        }
    }

    val Replay: ImageVector by lazy {
        icon24("Replay") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5.5f)
                arcTo(7f, 7f, 0f, true, true, 5.2f, 14f)
                moveTo(12f, 2.5f); lineTo(8.5f, 5.5f); lineTo(12f, 8.5f)
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon24("Pause") {
            path(fill = fill) {
                moveTo(6f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6f); close()
                moveTo(14f, 5f); horizontalLineTo(18f); verticalLineTo(19f); horizontalLineTo(14f); close()
            }
        }
    }

    val RadioButtonUnchecked: ImageVector by lazy {
        icon24("RadioButtonUnchecked") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, true, false, 12f, 20.5f)
                arcTo(8.5f, 8.5f, 0f, true, false, 12f, 3.5f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        icon24("Undo") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 7f); lineTo(4.5f, 11.5f); lineTo(9f, 16f)
                moveTo(5f, 11.5f); horizontalLineTo(14.5f)
                arcTo(4.5f, 4.5f, 0f, true, true, 14.5f, 20.5f)
                horizontalLineTo(12f)
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon24("SkipNext") {
            path(fill = fill) {
                moveTo(6f, 18f); lineTo(14.5f, 12f); lineTo(6f, 6f); close()
                moveTo(16f, 6f); horizontalLineTo(18f); verticalLineTo(18f); horizontalLineTo(16f); close()
            }
        }
    }

    val SwapHoriz: ImageVector by lazy {
        icon24("SwapHoriz") {
            path(
                stroke = fill,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 9f); horizontalLineTo(19f)
                moveTo(15.5f, 5.5f); lineTo(19f, 9f); lineTo(15.5f, 12.5f)
                moveTo(20f, 15f); horizontalLineTo(5f)
                moveTo(8.5f, 11.5f); lineTo(5f, 15f); lineTo(8.5f, 18.5f)
            }
        }
    }
}

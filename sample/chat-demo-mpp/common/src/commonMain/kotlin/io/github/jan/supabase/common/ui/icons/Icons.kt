package io.github.jan.supabase.common.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val key: ImageVector
    get() {
        if (_key != null) {
            return _key!!
        }
        _key =
            ImageVector.Builder(
                name = "key",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(5.59f, 13.41f)
                        quadTo(5f, 12.83f, 5f, 12f)
                        reflectiveQuadTo(5.59f, 10.59f)
                        reflectiveQuadTo(7f, 10f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        quadTo(9f, 11.18f, 9f, 12f)
                        reflectiveQuadTo(8.41f, 13.41f)
                        quadTo(7.83f, 14f, 7f, 14f)
                        reflectiveQuadTo(5.59f, 13.41f)
                        close()
                        moveTo(7f, 18f)
                        quadTo(4.5f, 18f, 2.75f, 16.25f)
                        reflectiveQuadTo(1f, 12f)
                        reflectiveQuadTo(2.75f, 7.75f)
                        reflectiveQuadTo(7f, 6f)
                        quadToRelative(1.68f, 0f, 3.04f, 0.82f)
                        reflectiveQuadTo(12.2f, 9f)
                        horizontalLineTo(21f)
                        lineToRelative(3f, 3f)
                        lineToRelative(-4.5f, 4.5f)
                        lineTo(17.5f, 15f)
                        lineToRelative(-2f, 1.5f)
                        lineTo(13.38f, 15f)
                        horizontalLineTo(12.2f)
                        quadToRelative(-0.8f, 1.35f, -2.16f, 2.18f)
                        reflectiveQuadTo(7f, 18f)
                        close()
                        moveTo(7f, 16f)
                        quadToRelative(1.4f, 0f, 2.46f, -0.85f)
                        reflectiveQuadTo(10.88f, 13f)
                        horizontalLineTo(14f)
                        lineToRelative(1.45f, 1.02f)
                        lineTo(17.5f, 12.5f)
                        lineToRelative(1.78f, 1.38f)
                        lineTo(21.15f, 12f)
                        lineToRelative(-1f, -1f)
                        horizontalLineTo(10.88f)
                        quadTo(10.53f, 9.7f, 9.46f, 8.85f)
                        reflectiveQuadTo(7f, 8f)
                        quadTo(5.35f, 8f, 4.18f, 9.17f)
                        reflectiveQuadTo(3f, 12f)
                        reflectiveQuadToRelative(1.17f, 2.82f)
                        reflectiveQuadTo(7f, 16f)
                        close()
                    }
                }
                .build()
        return _key!!
    }

private var _key: ImageVector? = null

@Suppress("CheckReturnValue")
public val visibility: ImageVector
    get() {
        if (_visibility != null) {
            return _visibility!!
        }
        _visibility =
            ImageVector.Builder(
                name = "visibility",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(15.19f, 14.69f)
                        quadTo(16.5f, 13.38f, 16.5f, 11.5f)
                        reflectiveQuadTo(15.19f, 8.31f)
                        reflectiveQuadTo(12f, 7f)
                        reflectiveQuadTo(8.81f, 8.31f)
                        reflectiveQuadTo(7.5f, 11.5f)
                        reflectiveQuadToRelative(1.31f, 3.19f)
                        reflectiveQuadTo(12f, 16f)
                        reflectiveQuadToRelative(3.19f, -1.31f)
                        close()
                        moveToRelative(-5.1f, -1.28f)
                        quadTo(9.3f, 12.63f, 9.3f, 11.5f)
                        reflectiveQuadTo(10.09f, 9.59f)
                        reflectiveQuadTo(12f, 8.8f)
                        reflectiveQuadToRelative(1.91f, 0.79f)
                        quadToRelative(0.79f, 0.79f, 0.79f, 1.91f)
                        reflectiveQuadToRelative(-0.79f, 1.91f)
                        reflectiveQuadTo(12f, 14.2f)
                        reflectiveQuadTo(10.09f, 13.41f)
                        close()
                        moveTo(5.35f, 16.96f)
                        quadTo(2.35f, 14.93f, 1f, 11.5f)
                        quadTo(2.35f, 8.07f, 5.35f, 6.04f)
                        reflectiveQuadTo(12f, 4f)
                        reflectiveQuadToRelative(6.65f, 2.04f)
                        reflectiveQuadTo(23f, 11.5f)
                        quadToRelative(-1.35f, 3.42f, -4.35f, 5.46f)
                        reflectiveQuadTo(12f, 19f)
                        reflectiveQuadTo(5.35f, 16.96f)
                        close()
                        moveTo(12f, 11.5f)
                        close()
                        moveToRelative(5.19f, 4.01f)
                        quadTo(19.55f, 14.02f, 20.8f, 11.5f)
                        quadTo(19.55f, 8.98f, 17.19f, 7.49f)
                        reflectiveQuadTo(12f, 6f)
                        quadTo(9.18f, 6f, 6.81f, 7.49f)
                        reflectiveQuadTo(3.2f, 11.5f)
                        quadToRelative(1.25f, 2.52f, 3.61f, 4.01f)
                        reflectiveQuadTo(12f, 17f)
                        reflectiveQuadToRelative(5.19f, -1.49f)
                        close()
                    }
                }
                .build()
        return _visibility!!
    }

private var _visibility: ImageVector? = null

@Suppress("CheckReturnValue")
public val visibility_off: ImageVector
    get() {
        if (_visibility_off != null) {
            return _visibility_off!!
        }
        _visibility_off =
            ImageVector.Builder(
                name = "visibility_off",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(16.1f, 13.3f)
                        lineTo(14.65f, 11.85f)
                        quadToRelative(0.22f, -1.18f, -0.67f, -2.2f)
                        quadTo(13.08f, 8.63f, 11.65f, 8.85f)
                        lineTo(10.2f, 7.4f)
                        quadTo(10.63f, 7.2f, 11.06f, 7.1f)
                        reflectiveQuadTo(12f, 7f)
                        quadToRelative(1.88f, 0f, 3.19f, 1.31f)
                        reflectiveQuadTo(16.5f, 11.5f)
                        quadToRelative(0f, 0.5f, -0.1f, 0.94f)
                        reflectiveQuadTo(16.1f, 13.3f)
                        close()
                        moveToRelative(3.2f, 3.15f)
                        lineToRelative(-1.45f, -1.4f)
                        quadToRelative(0.95f, -0.72f, 1.69f, -1.59f)
                        reflectiveQuadTo(20.8f, 11.5f)
                        quadTo(19.55f, 8.98f, 17.21f, 7.49f)
                        reflectiveQuadTo(12f, 6f)
                        quadTo(11.28f, 6f, 10.58f, 6.1f)
                        reflectiveQuadTo(9.2f, 6.4f)
                        lineTo(7.65f, 4.85f)
                        quadTo(8.68f, 4.42f, 9.75f, 4.21f)
                        reflectiveQuadTo(12f, 4f)
                        quadToRelative(3.78f, 0f, 6.73f, 2.09f)
                        reflectiveQuadTo(23f, 11.5f)
                        quadToRelative(-0.57f, 1.47f, -1.51f, 2.74f)
                        reflectiveQuadTo(19.3f, 16.45f)
                        close()
                        moveToRelative(0.5f, 6.15f)
                        lineTo(15.6f, 18.45f)
                        quadToRelative(-0.88f, 0.28f, -1.76f, 0.41f)
                        reflectiveQuadTo(12f, 19f)
                        quadTo(8.23f, 19f, 5.28f, 16.91f)
                        reflectiveQuadTo(1f, 11.5f)
                        quadTo(1.53f, 10.17f, 2.33f, 9.04f)
                        reflectiveQuadTo(4.15f, 7f)
                        lineTo(1.4f, 4.2f)
                        lineTo(2.8f, 2.8f)
                        lineTo(21.2f, 21.2f)
                        lineToRelative(-1.4f, 1.4f)
                        close()
                        moveTo(5.55f, 8.4f)
                        quadTo(4.83f, 9.05f, 4.23f, 9.82f)
                        reflectiveQuadTo(3.2f, 11.5f)
                        quadToRelative(1.25f, 2.52f, 3.59f, 4.01f)
                        reflectiveQuadTo(12f, 17f)
                        quadToRelative(0.5f, 0f, 0.98f, -0.06f)
                        reflectiveQuadTo(13.95f, 16.8f)
                        lineToRelative(-0.9f, -0.95f)
                        quadToRelative(-0.28f, 0.07f, -0.53f, 0.11f)
                        reflectiveQuadTo(12f, 16f)
                        quadTo(10.13f, 16f, 8.81f, 14.69f)
                        reflectiveQuadTo(7.5f, 11.5f)
                        quadToRelative(0f, -0.28f, 0.04f, -0.53f)
                        reflectiveQuadTo(7.65f, 10.45f)
                        lineTo(5.55f, 8.4f)
                        close()
                        moveToRelative(7.98f, 2.33f)
                        close()
                        moveTo(9.75f, 12.6f)
                        close()
                    }
                }
                .build()
        return _visibility_off!!
    }

private var _visibility_off: ImageVector? = null

@Suppress("CheckReturnValue")
public val mail: ImageVector
    get() {
        if (_mail != null) {
            return _mail!!
        }
        _mail =
            ImageVector.Builder(
                name = "mail",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(4f, 20f)
                        quadTo(3.18f, 20f, 2.59f, 19.41f)
                        reflectiveQuadTo(2f, 18f)
                        verticalLineTo(6f)
                        quadTo(2f, 5.18f, 2.59f, 4.59f)
                        reflectiveQuadTo(4f, 4f)
                        horizontalLineTo(20f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        quadTo(22f, 5.18f, 22f, 6f)
                        verticalLineTo(18f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(20f, 20f)
                        horizontalLineTo(4f)
                        close()
                        moveToRelative(8f, -7f)
                        lineTo(4f, 8f)
                        verticalLineTo(18f)
                        horizontalLineTo(20f)
                        verticalLineTo(8f)
                        lineToRelative(-8f, 5f)
                        close()
                        moveToRelative(0f, -2f)
                        lineTo(20f, 6f)
                        horizontalLineTo(4f)
                        lineToRelative(8f, 5f)
                        close()
                        moveTo(4f, 8f)
                        verticalLineTo(6f)
                        verticalLineTo(8f)
                        verticalLineTo(18f)
                        verticalLineTo(8f)
                        close()
                    }
                }
                .build()
        return _mail!!
    }

private var _mail: ImageVector? = null

@Suppress("CheckReturnValue")
public val delete: ImageVector
    get() {
        if (_delete != null) {
            return _delete!!
        }
        _delete =
            ImageVector.Builder(
                name = "delete",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(7f, 21f)
                        quadTo(6.18f, 21f, 5.59f, 20.41f)
                        reflectiveQuadTo(5f, 19f)
                        verticalLineTo(6f)
                        horizontalLineTo(4f)
                        verticalLineTo(4f)
                        horizontalLineTo(9f)
                        verticalLineTo(3f)
                        horizontalLineToRelative(6f)
                        verticalLineTo(4f)
                        horizontalLineToRelative(5f)
                        verticalLineTo(6f)
                        horizontalLineTo(19f)
                        verticalLineTo(19f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(17f, 21f)
                        horizontalLineTo(7f)
                        close()
                        moveTo(17f, 6f)
                        horizontalLineTo(7f)
                        verticalLineTo(19f)
                        horizontalLineTo(17f)
                        verticalLineTo(6f)
                        close()
                        moveTo(9f, 17f)
                        horizontalLineToRelative(2f)
                        verticalLineTo(8f)
                        horizontalLineTo(9f)
                        verticalLineToRelative(9f)
                        close()
                        moveToRelative(4f, 0f)
                        horizontalLineToRelative(2f)
                        verticalLineTo(8f)
                        horizontalLineTo(13f)
                        verticalLineToRelative(9f)
                        close()
                        moveTo(7f, 6f)
                        verticalLineTo(19f)
                        verticalLineTo(6f)
                        close()
                    }
                }
                .build()
        return _delete!!
    }

private var _delete: ImageVector? = null

@Suppress("CheckReturnValue")
public val send: ImageVector
    get() {
        if (_send != null) {
            return _send!!
        }
        _send =
            ImageVector.Builder(
                name = "send",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(3f, 20f)
                        verticalLineTo(4f)
                        lineToRelative(19f, 8f)
                        lineTo(3f, 20f)
                        close()
                        moveTo(5f, 17f)
                        lineTo(16.85f, 12f)
                        lineTo(5f, 7f)
                        verticalLineToRelative(3.5f)
                        lineTo(11f, 12f)
                        lineTo(5f, 13.5f)
                        verticalLineTo(17f)
                        close()
                        moveToRelative(0f, 0f)
                        verticalLineTo(12f)
                        verticalLineTo(7f)
                        verticalLineToRelative(3.5f)
                        verticalLineToRelative(3f)
                        verticalLineTo(17f)
                        close()
                    }
                }
                .build()
        return _send!!
    }

private var _send: ImageVector? = null

@Suppress("CheckReturnValue")
public val logout: ImageVector
    get() {
        if (_logout != null) {
            return _logout!!
        }
        _logout =
            ImageVector.Builder(
                name = "logout",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(5f, 21f)
                        quadTo(4.18f, 21f, 3.59f, 20.41f)
                        reflectiveQuadTo(3f, 19f)
                        verticalLineTo(5f)
                        quadTo(3f, 4.17f, 3.59f, 3.59f)
                        reflectiveQuadTo(5f, 3f)
                        horizontalLineToRelative(7f)
                        verticalLineTo(5f)
                        horizontalLineTo(5f)
                        verticalLineTo(19f)
                        horizontalLineToRelative(7f)
                        verticalLineToRelative(2f)
                        horizontalLineTo(5f)
                        close()
                        moveTo(16f, 17f)
                        lineTo(14.63f, 15.55f)
                        lineTo(17.18f, 13f)
                        horizontalLineTo(9f)
                        verticalLineTo(11f)
                        horizontalLineToRelative(8.18f)
                        lineTo(14.63f, 8.45f)
                        lineTo(16f, 7f)
                        lineToRelative(5f, 5f)
                        lineToRelative(-5f, 5f)
                        close()
                    }
                }
                .build()
        return _logout!!
    }

private var _logout: ImageVector? = null

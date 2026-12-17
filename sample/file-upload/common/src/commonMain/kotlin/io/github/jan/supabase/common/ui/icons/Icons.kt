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
public val image: ImageVector
    get() {
        if (_image != null) {
            return _image!!
        }
        _image =
            ImageVector.Builder(
                name = "image",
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
                        horizontalLineTo(19f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(21f, 5f)
                        verticalLineTo(19f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(19f, 21f)
                        horizontalLineTo(5f)
                        close()
                        moveTo(5f, 19f)
                        horizontalLineTo(19f)
                        verticalLineTo(5f)
                        horizontalLineTo(5f)
                        verticalLineTo(19f)
                        close()
                        moveTo(6f, 17f)
                        horizontalLineTo(18f)
                        lineTo(14.25f, 12f)
                        lineToRelative(-3f, 4f)
                        lineTo(9f, 13f)
                        lineTo(6f, 17f)
                        close()
                        moveTo(5f, 19f)
                        verticalLineTo(5f)
                        verticalLineTo(19f)
                        close()
                    }
                }
                .build()
        return _image!!
    }

private var _image: ImageVector? = null

@Suppress("CheckReturnValue")
public val video_file: ImageVector
    get() {
        if (_video_file != null) {
            return _video_file!!
        }
        _video_file =
            ImageVector.Builder(
                name = "video_file",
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
                        moveTo(9f, 18f)
                        horizontalLineToRelative(4f)
                        quadToRelative(0.43f, 0f, 0.71f, -0.29f)
                        quadTo(14f, 17.43f, 14f, 17f)
                        verticalLineTo(16f)
                        lineToRelative(2f, 1.05f)
                        verticalLineToRelative(-4.1f)
                        lineTo(14f, 14f)
                        verticalLineTo(13f)
                        quadToRelative(0f, -0.43f, -0.29f, -0.71f)
                        reflectiveQuadTo(13f, 12f)
                        horizontalLineTo(9f)
                        quadTo(8.58f, 12f, 8.29f, 12.29f)
                        reflectiveQuadTo(8f, 13f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.43f, 0.29f, 0.71f)
                        quadTo(8.58f, 18f, 9f, 18f)
                        close()
                        moveTo(6f, 22f)
                        quadTo(5.18f, 22f, 4.59f, 21.41f)
                        reflectiveQuadTo(4f, 20f)
                        verticalLineTo(4f)
                        quadTo(4f, 3.17f, 4.59f, 2.59f)
                        reflectiveQuadTo(6f, 2f)
                        horizontalLineToRelative(8f)
                        lineToRelative(6f, 6f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(18f, 22f)
                        horizontalLineTo(6f)
                        close()
                        moveTo(13f, 9f)
                        verticalLineTo(4f)
                        horizontalLineTo(6f)
                        verticalLineTo(20f)
                        horizontalLineTo(18f)
                        verticalLineTo(9f)
                        horizontalLineTo(13f)
                        close()
                        moveTo(6f, 4f)
                        verticalLineTo(9f)
                        verticalLineTo(4f)
                        verticalLineTo(9f)
                        verticalLineTo(20f)
                        verticalLineTo(4f)
                        close()
                    }
                }
                .build()
        return _video_file!!
    }

private var _video_file: ImageVector? = null

@Suppress("CheckReturnValue")
public val audio_file: ImageVector
    get() {
        if (_audio_file != null) {
            return _audio_file!!
        }
        _audio_file =
            ImageVector.Builder(
                name = "audio_file",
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
                        moveTo(10.75f, 19f)
                        quadToRelative(0.95f, 0f, 1.6f, -0.65f)
                        reflectiveQuadTo(13f, 16.75f)
                        verticalLineTo(13f)
                        horizontalLineToRelative(3f)
                        verticalLineTo(11f)
                        horizontalLineTo(12f)
                        verticalLineToRelative(3.88f)
                        quadToRelative(-0.27f, -0.2f, -0.59f, -0.29f)
                        reflectiveQuadTo(10.75f, 14.5f)
                        quadToRelative(-0.95f, 0f, -1.6f, 0.65f)
                        reflectiveQuadTo(8.5f, 16.75f)
                        reflectiveQuadToRelative(0.65f, 1.6f)
                        reflectiveQuadTo(10.75f, 19f)
                        close()
                        moveTo(6f, 22f)
                        quadTo(5.18f, 22f, 4.59f, 21.41f)
                        reflectiveQuadTo(4f, 20f)
                        verticalLineTo(4f)
                        quadTo(4f, 3.17f, 4.59f, 2.59f)
                        reflectiveQuadTo(6f, 2f)
                        horizontalLineToRelative(8f)
                        lineToRelative(6f, 6f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(18f, 22f)
                        horizontalLineTo(6f)
                        close()
                        moveTo(13f, 9f)
                        verticalLineTo(4f)
                        horizontalLineTo(6f)
                        verticalLineTo(20f)
                        horizontalLineTo(18f)
                        verticalLineTo(9f)
                        horizontalLineTo(13f)
                        close()
                        moveTo(6f, 4f)
                        verticalLineTo(9f)
                        verticalLineTo(4f)
                        verticalLineTo(9f)
                        verticalLineTo(20f)
                        verticalLineTo(4f)
                        close()
                    }
                }
                .build()
        return _audio_file!!
    }

private var _audio_file: ImageVector? = null

@Suppress("CheckReturnValue")
public val description: ImageVector
    get() {
        if (_description != null) {
            return _description!!
        }
        _description =
            ImageVector.Builder(
                name = "description",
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
                        moveTo(8f, 18f)
                        horizontalLineToRelative(8f)
                        verticalLineTo(16f)
                        horizontalLineTo(8f)
                        verticalLineToRelative(2f)
                        close()
                        moveTo(8f, 14f)
                        horizontalLineToRelative(8f)
                        verticalLineTo(12f)
                        horizontalLineTo(8f)
                        verticalLineToRelative(2f)
                        close()
                        moveTo(6f, 22f)
                        quadTo(5.18f, 22f, 4.59f, 21.41f)
                        reflectiveQuadTo(4f, 20f)
                        verticalLineTo(4f)
                        quadTo(4f, 3.17f, 4.59f, 2.59f)
                        reflectiveQuadTo(6f, 2f)
                        horizontalLineToRelative(8f)
                        lineToRelative(6f, 6f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(18f, 22f)
                        horizontalLineTo(6f)
                        close()
                        moveTo(13f, 9f)
                        verticalLineTo(4f)
                        horizontalLineTo(6f)
                        verticalLineTo(20f)
                        horizontalLineTo(18f)
                        verticalLineTo(9f)
                        horizontalLineTo(13f)
                        close()
                        moveTo(6f, 4f)
                        verticalLineTo(9f)
                        verticalLineTo(4f)
                        verticalLineTo(9f)
                        verticalLineTo(20f)
                        verticalLineTo(4f)
                        close()
                    }
                }
                .build()
        return _description!!
    }

private var _description: ImageVector? = null

@Suppress("CheckReturnValue")
public val upload_file: ImageVector
    get() {
        if (_upload_file != null) {
            return _upload_file!!
        }
        _upload_file =
            ImageVector.Builder(
                name = "upload_file",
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
                        moveTo(11f, 19f)
                        horizontalLineToRelative(2f)
                        verticalLineTo(14.83f)
                        lineToRelative(1.6f, 1.6f)
                        lineTo(16f, 15f)
                        lineTo(12f, 11f)
                        lineTo(8f, 15f)
                        lineToRelative(1.43f, 1.4f)
                        lineTo(11f, 14.83f)
                        verticalLineTo(19f)
                        close()
                        moveTo(6f, 22f)
                        quadTo(5.18f, 22f, 4.59f, 21.41f)
                        reflectiveQuadTo(4f, 20f)
                        verticalLineTo(4f)
                        quadTo(4f, 3.17f, 4.59f, 2.59f)
                        reflectiveQuadTo(6f, 2f)
                        horizontalLineToRelative(8f)
                        lineToRelative(6f, 6f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(18f, 22f)
                        horizontalLineTo(6f)
                        close()
                        moveTo(13f, 9f)
                        verticalLineTo(4f)
                        horizontalLineTo(6f)
                        verticalLineTo(20f)
                        horizontalLineTo(18f)
                        verticalLineTo(9f)
                        horizontalLineTo(13f)
                        close()
                        moveTo(6f, 4f)
                        verticalLineTo(9f)
                        verticalLineTo(4f)
                        verticalLineTo(9f)
                        verticalLineTo(20f)
                        verticalLineTo(4f)
                        close()
                    }
                }
                .build()
        return _upload_file!!
    }

private var _upload_file: ImageVector? = null

@Suppress("CheckReturnValue")
public val play_arrow: ImageVector
    get() {
        if (_play_arrow != null) {
            return _play_arrow!!
        }
        _play_arrow =
            ImageVector.Builder(
                name = "play_arrow",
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
                        moveTo(8f, 19f)
                        verticalLineTo(5f)
                        lineToRelative(11f, 7f)
                        lineTo(8f, 19f)
                        close()
                        moveToRelative(2f, -7f)
                        close()
                        moveToRelative(0f, 3.35f)
                        lineTo(15.25f, 12f)
                        lineTo(10f, 8.65f)
                        verticalLineToRelative(6.7f)
                        close()
                    }
                }
                .build()
        return _play_arrow!!
    }

private var _play_arrow: ImageVector? = null

@Suppress("CheckReturnValue")
public val check: ImageVector
    get() {
        if (_check != null) {
            return _check!!
        }
        _check =
            ImageVector.Builder(
                name = "check",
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
                        moveTo(9.55f, 18f)
                        lineTo(3.85f, 12.3f)
                        lineTo(5.28f, 10.88f)
                        lineToRelative(4.28f, 4.28f)
                        lineTo(18.73f, 5.97f)
                        lineTo(20.15f, 7.4f)
                        lineTo(9.55f, 18f)
                        close()
                    }
                }
                .build()
        return _check!!
    }

private var _check: ImageVector? = null

@Suppress("CheckReturnValue")
public val close: ImageVector
    get() {
        if (_close != null) {
            return _close!!
        }
        _close =
            ImageVector.Builder(
                name = "close",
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
                        moveTo(6.4f, 19f)
                        lineTo(5f, 17.6f)
                        lineTo(10.6f, 12f)
                        lineTo(5f, 6.4f)
                        lineTo(6.4f, 5f)
                        lineTo(12f, 10.6f)
                        lineTo(17.6f, 5f)
                        lineTo(19f, 6.4f)
                        lineTo(13.4f, 12f)
                        lineTo(19f, 17.6f)
                        lineTo(17.6f, 19f)
                        lineTo(12f, 13.4f)
                        lineTo(6.4f, 19f)
                        close()
                    }
                }
                .build()
        return _close!!
    }

private var _close: ImageVector? = null

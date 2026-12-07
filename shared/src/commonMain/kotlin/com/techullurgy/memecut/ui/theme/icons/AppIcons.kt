package com.techullurgy.memecut.ui.theme.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import com.techullurgy.memecut.ui.theme.BrandInk
import com.techullurgy.memecut.ui.theme.BrandYellow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private fun icon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = SolidColor(Color.Black)
    ).build()

internal val icon_close: ImageVector by lazy {
    icon("close", "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z")
}

internal val icon_text_add: ImageVector by lazy {
    icon("text_add", "M2.5 4v3h5v12h3V7h5V4h-13zM21.5 9h-9v3h3v7h3v-7h3V9z")
}

internal val icon_share: ImageVector by lazy {
    icon(
        "share",
        "M18 16.08c-0.76 0-1.44 0.3-1.96 0.77L8.91 12.7c0.05-0.23 0.09-0.46 0.09-0.7s-0.04-0.47-0.09-0.7l7.05-4.11c0.54 0.5 1.25 0.81 2.04 0.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 0.24 0.04 0.47 0.09 0.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c0.79 0 1.5-0.31 2.04-0.81l7.12 4.16c-0.05 0.21-0.08 0.43-0.08 0.65 0 1.61 1.31 2.92 2.92 2.92s2.92-1.31 2.92-2.92-1.31-2.92-2.92-2.92z"
    )
}

/**
 * The app logo (same artwork as the launcher icon foreground). It is multi-coloured, so draw it
 * with `Image`/`Icon(tint = Color.Unspecified)`, not with a tint.
 */
internal val app_logo: ImageVector by lazy {
    fun fill(path: String, color: Color) = Triple(path, color, false)
    val ink = BrandInk
    val shapes = listOf(
        fill("M312,152H712A160,160 0 0 1 872,312V712A160,160 0 0 1 712,872H312A160,160 0 0 1 152,712V312A160,160 0 0 1 312,152Z", ink),
        fill("M320,250H704A70,70 0 0 1 774,320V490A70,70 0 0 1 704,560H320A70,70 0 0 1 250,490V320A70,70 0 0 1 320,250Z", BrandYellow),
        fill("M330,555L292,680L462,555Z", BrandYellow),
        fill("M343,350H597A23,23 0 0 1 620,373V373A23,23 0 0 1 597,396H343A23,23 0 0 1 320,373V373A23,23 0 0 1 343,350Z", ink),
        fill("M343,440H687A23,23 0 0 1 710,463V463A23,23 0 0 1 687,486H343A23,23 0 0 1 320,463V463A23,23 0 0 1 343,440Z", ink),
    )
    val strokes = listOf(
        "M790,600Q780,745 560,740",
        "M602,708L560,740L600,772",
    )
    ImageVector.Builder(
        name = "app_logo",
        defaultWidth = 108.dp,
        defaultHeight = 108.dp,
        viewportWidth = 1024f,
        viewportHeight = 1024f
    ).apply {
        addGroup(pivotX = 512f, pivotY = 512f, scaleX = 0.855f, scaleY = 0.855f)
        shapes.forEach { (path, color, _) ->
            addPath(PathParser().parsePathString(path).toNodes(), fill = SolidColor(color))
        }
        strokes.forEach { path ->
            addPath(
                PathParser().parsePathString(path).toNodes(),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 26f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        clearGroup()
    }.build()
}

internal val icon_add_photo: ImageVector by lazy {
    icon(
        "add_photo",
        "M19 7v2.99s-1.99.01-2 0V7h-3s.01-1.99 0-2h3V2h2v3h3v2h-3zm-3 4V8h-3V5H5c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2v-8h-3zM5 19l3-4 2 3 3-4 4 5H5z"
    )
}

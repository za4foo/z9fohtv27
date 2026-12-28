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
 * Custom crisp 24x24 navigation vectors matching the floating capsule dock design:
 * 1. Home house with door cutout
 * 2. Film reel with 4 circular holes + film tail
 * 3. Retro TV with antennas and "TV" inside screen
 * 4. Calendar with top binding tabs and star cutout
 */
object NavDockIcons {
  val HomeHouse: ImageVector by lazy {
    ImageVector.Builder(
      name = "NavHomeHouse",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply {
      path(
        fill = SolidColor(Color.White),
        pathFillType = PathFillType.EvenOdd,
      ) {
        // Outer house silhouette
        moveTo(12f, 2.8f)
        lineTo(3.2f, 10.2f)
        curveTo(2.7f, 10.6f, 3.0f, 11.4f, 3.6f, 11.4f)
        lineTo(5.2f, 11.4f)
        lineTo(5.2f, 19.6f)
        curveTo(5.2f, 20.5f, 5.9f, 21.2f, 6.8f, 21.2f)
        lineTo(17.2f, 21.2f)
        curveTo(18.1f, 21.2f, 18.8f, 20.5f, 18.8f, 19.6f)
        lineTo(18.8f, 11.4f)
        lineTo(20.4f, 11.4f)
        curveTo(21.0f, 11.4f, 21.3f, 10.6f, 20.8f, 10.2f)
        close()
        // Center arched doorway cutout
        moveTo(10.1f, 21.2f)
        lineTo(10.1f, 15.2f)
        curveTo(10.1f, 14.4f, 10.7f, 13.8f, 11.5f, 13.8f)
        lineTo(12.5f, 13.8f)
        curveTo(13.3f, 13.8f, 13.9f, 14.4f, 13.9f, 15.2f)
        lineTo(13.9f, 21.2f)
        close()
      }
    }.build()
  }

  val FilmReel: ImageVector by lazy {
    ImageVector.Builder(
      name = "NavFilmReel",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply {
      path(
        fill = SolidColor(Color.White),
        pathFillType = PathFillType.EvenOdd,
      ) {
        // Outer circle centered at (11.5, 11.5), radius 8.5
        moveTo(11.5f, 3f)
        arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 20f)
        arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 3f)
        close()

        // Trailing film strip tail at bottom right
        moveTo(12.5f, 18.2f)
        lineTo(20.8f, 18.2f)
        curveTo(21.4f, 18.2f, 21.8f, 18.6f, 21.8f, 19.2f)
        curveTo(21.8f, 19.8f, 21.4f, 20.2f, 20.8f, 20.2f)
        lineTo(11.5f, 20.2f)
        close()

        // Center tiny axle hole (r=1.3 at 11.5, 11.5)
        moveTo(11.5f, 10.2f)
        arcTo(1.3f, 1.3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 12.8f)
        arcTo(1.3f, 1.3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 10.2f)
        close()

        // Top hole (r=2.1 at 11.5, 6.6)
        moveTo(11.5f, 4.5f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 8.7f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 4.5f)
        close()

        // Bottom hole (r=2.1 at 11.5, 16.4)
        moveTo(11.5f, 14.3f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 18.5f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.5f, 14.3f)
        close()

        // Left hole (r=2.1 at 6.6, 11.5)
        moveTo(6.6f, 9.4f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 6.6f, 13.6f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 6.6f, 9.4f)
        close()

        // Right hole (r=2.1 at 16.4, 11.5)
        moveTo(16.4f, 9.4f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 16.4f, 13.6f)
        arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 16.4f, 9.4f)
        close()
      }
    }.build()
  }

  val RetroLiveTv: ImageVector by lazy {
    ImageVector.Builder(
      name = "NavRetroLiveTv",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply {
      // V-antennas on top
      path(
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
      ) {
        moveTo(8.5f, 3.2f)
        lineTo(12f, 6.8f)
        lineTo(15.5f, 3.2f)
      }
      // TV Screen rounded body with "TV" cutout
      path(
        fill = SolidColor(Color.White),
        pathFillType = PathFillType.EvenOdd,
      ) {
        // Outer rounded rect x: 3..21, y: 6.8..19.4, corner radius 2.5
        moveTo(5.5f, 6.8f)
        lineTo(18.5f, 6.8f)
        curveTo(19.9f, 6.8f, 21f, 7.9f, 21f, 9.3f)
        lineTo(21f, 16.9f)
        curveTo(21f, 18.3f, 19.9f, 19.4f, 18.5f, 19.4f)
        lineTo(5.5f, 19.4f)
        curveTo(4.1f, 19.4f, 3f, 18.3f, 3f, 16.9f)
        lineTo(3f, 9.3f)
        curveTo(3f, 7.9f, 4.1f, 6.8f, 5.5f, 6.8f)
        close()

        // Letter "T" cutout
        moveTo(6.8f, 10.3f)
        lineTo(11.4f, 10.3f)
        lineTo(11.4f, 11.7f)
        lineTo(9.8f, 11.7f)
        lineTo(9.8f, 16.1f)
        lineTo(8.4f, 16.1f)
        lineTo(8.4f, 11.7f)
        lineTo(6.8f, 11.7f)
        close()

        // Letter "V" cutout
        moveTo(12.2f, 10.3f)
        lineTo(13.7f, 10.3f)
        lineTo(14.8f, 14.2f)
        lineTo(15.9f, 10.3f)
        lineTo(17.4f, 10.3f)
        lineTo(15.5f, 16.1f)
        lineTo(14.1f, 16.1f)
        close()
      }
      // Bottom stand bar
      path(
        stroke = SolidColor(Color.White),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(8f, 21f)
        lineTo(16f, 21f)
      }
    }.build()
  }

  val EventStarCalendar: ImageVector by lazy {
    ImageVector.Builder(
      name = "NavEventStarCalendar",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    ).apply {
      // Top binding rings
      path(
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
      ) {
        moveTo(8f, 2.8f)
        lineTo(8f, 5.5f)
        moveTo(16f, 2.8f)
        lineTo(16f, 5.5f)
      }
      // Calendar card + top header bar gap + 5-point star cutout
      path(
        fill = SolidColor(Color.White),
        pathFillType = PathFillType.EvenOdd,
      ) {
        // Outer rounded rect x: 3.5..20.5, y: 4.5..20.8
        moveTo(6f, 4.5f)
        lineTo(18f, 4.5f)
        curveTo(19.4f, 4.5f, 20.5f, 5.6f, 20.5f, 7f)
        lineTo(20.5f, 18.3f)
        curveTo(20.5f, 19.7f, 19.4f, 20.8f, 18f, 20.8f)
        lineTo(6f, 20.8f)
        curveTo(4.6f, 20.8f, 3.5f, 19.7f, 3.5f, 18.3f)
        lineTo(3.5f, 7f)
        curveTo(3.5f, 5.6f, 4.6f, 4.5f, 6f, 4.5f)
        close()

        // Horizontal header divider slit
        moveTo(5.2f, 8.2f)
        lineTo(18.8f, 8.2f)
        lineTo(18.8f, 9.4f)
        lineTo(5.2f, 9.4f)
        close()

        // 5-point star cutout centered at (12, 14.8)
        moveTo(12f, 11.1f)
        lineTo(13.05f, 13.35f)
        lineTo(15.55f, 13.68f)
        lineTo(13.72f, 15.42f)
        lineTo(14.18f, 17.9f)
        lineTo(12f, 16.7f)
        lineTo(9.82f, 17.9f)
        lineTo(10.28f, 15.42f)
        lineTo(8.45f, 13.68f)
        lineTo(10.95f, 13.35f)
        close()
      }
    }.build()
  }
}

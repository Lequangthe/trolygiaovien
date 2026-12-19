package com.trolygiaovien.util

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

object ScreenMetricsLogger {
    private const val TAG = "SS_A54_METRICS"

    @Composable
    fun LogScreenMetrics() {
        val context = LocalContext.current
        val configuration = LocalConfiguration.current

        LaunchedEffect(Unit) {
            val displayMetrics = context.resources.displayMetrics
            val densityValue = displayMetrics.density
            val dpi = displayMetrics.densityDpi

            val widthPx = displayMetrics.widthPixels
            val heightPx = displayMetrics.heightPixels

            val widthDp = configuration.screenWidthDp
            val heightDp = configuration.screenHeightDp

            // Get status bar & navigation bar heights
            var statusBarHeightPx = 0
            val statusBarResId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
            if (statusBarResId > 0) {
                statusBarHeightPx = context.resources.getDimensionPixelSize(statusBarResId)
            }
            val statusBarHeightDp = (statusBarHeightPx / densityValue).toInt()

            var navBarHeightPx = 0
            val navBarResId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
            if (navBarResId > 0) {
                navBarHeightPx = context.resources.getDimensionPixelSize(navBarResId)
            }
            val navBarHeightDp = (navBarHeightPx / densityValue).toInt()

            Log.i(TAG, "==================================================")
            Log.i(TAG, "📱 SAMSUNG GALAXY A54 5G SCREEN METRICS REPORT")
            Log.i(TAG, "• Pixel Resolution: $widthPx x $heightPx px")
            Log.i(TAG, "• Viewport DP Size: ${widthDp}dp x ${heightDp}dp")
            Log.i(TAG, "• Density Scale: $densityValue (DPI: $dpi)")
            Log.i(TAG, "• Status Bar / Notch Height: $statusBarHeightPx px (${statusBarHeightDp}dp)")
            Log.i(TAG, "• Navigation Bar Height: $navBarHeightPx px (${navBarHeightDp}dp)")
            Log.i(TAG, "==================================================")
        }
    }
}

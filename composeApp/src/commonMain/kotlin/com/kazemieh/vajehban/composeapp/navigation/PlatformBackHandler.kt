package com.kazemieh.vajehban.composeapp.navigation

import androidx.compose.runtime.Composable

/**
 * Multiplatform back-button interceptor.
 * On Android it delegates to [androidx.activity.compose.BackHandler]; on other platforms it is a no-op.
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)

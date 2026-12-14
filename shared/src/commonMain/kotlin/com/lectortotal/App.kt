package com.lectortotal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.rememberNavController
import com.lectortotal.ui.navigation.LectorNavGraph
import com.lectortotal.ui.theme.LectorTotalTheme
import com.lectortotal.util.LoadedDocument

@Composable
fun App(
    onImportFile: () -> Unit = {},
    pendingImportResult: Result<LoadedDocument>? = null,
    onImportResultConsumed: () -> Unit = {}
) {
    LectorTotalTheme {
        val navController = rememberNavController()
        LectorNavGraph(
            navController = navController,
            onImportFile = onImportFile,
            pendingImportResult = pendingImportResult,
            onImportResultConsumed = onImportResultConsumed
        )
    }
}

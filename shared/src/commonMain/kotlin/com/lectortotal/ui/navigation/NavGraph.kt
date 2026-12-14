package com.lectortotal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lectortotal.ui.screens.AddSourceScreen
import com.lectortotal.ui.screens.LibraryScreen
import com.lectortotal.ui.screens.ReaderScreen
import com.lectortotal.ui.screens.SettingsScreen
import com.lectortotal.ui.viewmodel.LibraryViewModel
import com.lectortotal.util.LoadedDocument

object Routes {
    const val LIBRARY = "library"
    const val READER = "reader/{bookId}"
    const val SETTINGS = "settings"
    const val ADD_SOURCE = "add_source"

    fun reader(bookId: Long) = "reader/$bookId"
}

@Composable
fun LectorNavGraph(
    navController: NavHostController,
    startDestination: String = Routes.LIBRARY,
    onImportFile: () -> Unit = {},
    pendingImportResult: Result<LoadedDocument>? = null,
    onImportResultConsumed: () -> Unit = {}
) {
    val libraryViewModel: LibraryViewModel = viewModel()

    // Consumir resultado de importación
    LaunchedEffect(pendingImportResult) {
        pendingImportResult?.let {
            libraryViewModel.onDocumentLoaded(it)
            onImportResultConsumed()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LIBRARY) {
            LibraryScreen(
                viewModel = libraryViewModel,
                onOpenBook = { id -> navController.navigate(Routes.reader(id)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onAddSource = { navController.navigate(Routes.ADD_SOURCE) },
                onImportFile = onImportFile
            )
        }
        composable(
            route = Routes.READER,
            arguments = listOf(navArgument("bookId") { type = NavType.LongType })
        ) { backStack ->
            val bookId = backStack.arguments?.getLong("bookId") ?: return@composable
            ReaderScreen(
                bookId = bookId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ADD_SOURCE) {
            AddSourceScreen(onBack = { navController.popBackStack() })
        }
    }
}

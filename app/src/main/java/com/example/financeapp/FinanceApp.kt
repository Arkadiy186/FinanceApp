package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceApp(viewModelFactory: ViewModelProvider.Factory) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = HISTORY_ROUTE) {
        composable(HISTORY_ROUTE) { entry ->
            val viewModel: HistoryViewModel = viewModel(viewModelStoreOwner = entry, factory = viewModelFactory)
            val state by viewModel.state.collectAsStateWithLifecycle()

            HistoryScreen(
                state = state,
                onRetry = { viewModel.onIntent(HistoryIntent.Retry) },
                onAddTransaction = {
                    navController.navigate(EDITOR_ROUTE) { launchSingleTop = true }
                },
            )
        }
        composable(EDITOR_ROUTE) { entry ->
            val viewModel: EditorViewModel = viewModel(viewModelStoreOwner = entry, factory = viewModelFactory)
            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(state.status) {
                if (state.status == EditorStatus.SAVED && navController.currentBackStackEntry == entry) {
                    navController.popBackStack()
                }
            }
            EditorScreen(state = state, onIntent = viewModel::onIntent)
        }
    }
}

package com.fieldwise.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fieldwise.app.ui.screens.DiagnosisScreen
import com.fieldwise.app.ui.screens.GuidedRepairScreen
import com.fieldwise.app.ui.screens.HomeScreen
import com.fieldwise.app.ui.screens.JobReportScreen
import com.fieldwise.app.ui.screens.ScanScreen
import com.fieldwise.app.ui.screens.TaskVerifiedScreen
import com.fieldwise.app.viewmodel.AppViewModel
import com.fieldwise.app.viewmodel.DiagnosisViewModel

@Composable
fun FieldwiseNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route
) {
    // Activity-scoped AppViewModel — same instance shared across screens
    val appViewModel: AppViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToScan = { navController.navigate(Screen.Scan.route) }
            )
        }

        composable(Screen.Scan.route) {
            ScanScreen(
                onNavigateToDiagnosis = { navController.navigate(Screen.Diagnosis.route) },
                onBackClick = { navController.popBackStack() },
                appViewModel = appViewModel
            )
        }

        composable(Screen.Diagnosis.route) {
            // Screen-scoped DiagnosisViewModel — gets recreated on each navigation
            val diagnosisViewModel: DiagnosisViewModel = viewModel()
            val diagnosisResult by appViewModel.diagnosisResult.collectAsStateWithLifecycle()

            // Load real result from AppViewModel if available; fall back to mock data
            LaunchedEffect(diagnosisResult) {
                diagnosisResult?.let { result ->
                    diagnosisViewModel.loadResult(result)
                    appViewModel.clearDiagnosisResult()
                }
            }

            DiagnosisScreen(
                onNavigateToGuidedRepair = { navController.navigate(Screen.GuidedRepair.route) },
                onBackClick = { navController.popBackStack() },
                viewModel = diagnosisViewModel
            )
        }

        composable(Screen.GuidedRepair.route) {
            GuidedRepairScreen(
                onNavigateToTaskVerified = { navController.navigate(Screen.TaskVerified.route) },
                onBackClick = { navController.popBackStack() },
                appViewModel = appViewModel
            )
        }

        composable(Screen.TaskVerified.route) {
            TaskVerifiedScreen(
                onNavigateToJobReport = { navController.navigate(Screen.JobReport.route) },
                onBackClick = { navController.popBackStack() },
                appViewModel = appViewModel
            )
        }

        composable(Screen.JobReport.route) {
            JobReportScreen(
                onNavigateToHome = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onBackClick = { navController.popBackStack() },
                appViewModel = appViewModel
            )
        }
    }
}

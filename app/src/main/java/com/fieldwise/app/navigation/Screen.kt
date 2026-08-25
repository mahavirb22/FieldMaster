package com.fieldwise.app.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Fieldwise Home")
    object Scan : Screen("scan", "Scan Object")
    object Diagnosis : Screen("diagnosis", "Diagnosis")
    object GuidedRepair : Screen("guided_repair", "Guided Repair")
    object TaskVerified : Screen("task_verified", "Task Verified")
    object JobReport : Screen("job_report", "Job Report")
}

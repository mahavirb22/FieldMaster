package com.fieldwise.app.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fieldwise.app.ui.theme.CanvasBackground
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary

data class BottomNavItem(
    val label: String,
    val route: String,
    val iconText: String
)

val defaultBottomNavItems = listOf(
    BottomNavItem("Home", "home", "⌂"),
    BottomNavItem("Scan", "scan", "⌖"),
    BottomNavItem("Jobs", "jobs", "≡"),
    BottomNavItem("Profile", "profile", "👤")
)

@Composable
fun FieldwiseBottomNavigation(
    selectedRoute: String = "home",
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = Color.White,
        contentColor = DeepNavy,
        tonalElevation = 8.dp
    ) {
        defaultBottomNavItems.forEach { item ->
            val isSelected = item.route == selectedRoute
            NavigationBarItem(
                selected = isSelected,
                onClick = { onItemClick(item) },
                icon = {
                    Text(
                        text = item.iconText,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isSelected) CoralPrimary else SoftGraySecondary
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) CoralPrimary else SoftGraySecondary
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CoralPrimary,
                    selectedTextColor = CoralPrimary,
                    indicatorColor = Color(0xFFFEECE9),
                    unselectedIconColor = SoftGraySecondary,
                    unselectedTextColor = SoftGraySecondary
                )
            )
        }
    }
}

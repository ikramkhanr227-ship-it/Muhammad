package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.UserRole
import com.example.ui.theme.FarmGreenDark
import com.example.ui.theme.FarmGreenPrimary
import com.example.ui.viewmodel.FarmScreen
import com.example.ui.viewmodel.FarmViewModel

@Composable
fun FarmBottomNavigation(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()

    // Primary quick items for bottom nav
    val mainItems = when (currentRole) {
        UserRole.EMPLOYEE -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ATTENDANCE,
            FarmScreen.TASKS,
            FarmScreen.PROFILE_SECURITY
        )
        UserRole.ACCOUNTANT -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.SALARIES,
            FarmScreen.FINANCE,
            FarmScreen.MILK,
            FarmScreen.REPORTS
        )
        UserRole.MANAGER -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ANIMALS,
            FarmScreen.FEED,
            FarmScreen.MILK,
            FarmScreen.TASKS
        )
        UserRole.DIRECTOR -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ANIMALS,
            FarmScreen.MILK,
            FarmScreen.FINANCE,
            FarmScreen.REPORTS
        )
        UserRole.ADMIN -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.USER_MANAGEMENT,
            FarmScreen.ANIMALS,
            FarmScreen.MILK,
            FarmScreen.REPORTS
        )
    }

    NavigationBar(
        modifier = modifier
            .testTag("farm_bottom_navigation")
            .windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        mainItems.forEach { screen ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { viewModel.currentScreen.value = screen },
                icon = {
                    Text(
                        text = screen.iconEmoji,
                        fontSize = if (isSelected) 20.sp else 18.sp
                    )
                },
                label = {
                    Text(
                        text = screen.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = FarmGreenPrimary.copy(alpha = 0.15f),
                    selectedTextColor = FarmGreenDark,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun FarmModuleQuickScroll(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val scrollState = rememberScrollState()

    val availableScreens = when (currentRole) {
        UserRole.EMPLOYEE -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ATTENDANCE,
            FarmScreen.TASKS,
            FarmScreen.WEATHER,
            FarmScreen.ALERTS,
            FarmScreen.PROFILE_SECURITY
        )
        UserRole.ACCOUNTANT -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.SALARIES,
            FarmScreen.FINANCE,
            FarmScreen.MILK,
            FarmScreen.REPORTS,
            FarmScreen.ALERTS,
            FarmScreen.PROFILE_SECURITY
        )
        UserRole.MANAGER -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ANIMALS,
            FarmScreen.FEED,
            FarmScreen.EMPLOYEES,
            FarmScreen.ATTENDANCE,
            FarmScreen.TASKS,
            FarmScreen.MILK,
            FarmScreen.WEATHER,
            FarmScreen.ALERTS,
            FarmScreen.REPORTS,
            FarmScreen.PROFILE_SECURITY
        )
        UserRole.DIRECTOR -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.ANIMALS,
            FarmScreen.FEED,
            FarmScreen.EMPLOYEES,
            FarmScreen.ATTENDANCE,
            FarmScreen.SALARIES,
            FarmScreen.FINANCE,
            FarmScreen.MILK,
            FarmScreen.TASKS,
            FarmScreen.WEATHER,
            FarmScreen.ALERTS,
            FarmScreen.REPORTS,
            FarmScreen.FARM_SETTINGS,
            FarmScreen.PROFILE_SECURITY
        )
        UserRole.ADMIN -> listOf(
            FarmScreen.DASHBOARD,
            FarmScreen.USER_MANAGEMENT,
            FarmScreen.ANIMALS,
            FarmScreen.FEED,
            FarmScreen.MILK,
            FarmScreen.EMPLOYEES,
            FarmScreen.ATTENDANCE,
            FarmScreen.SALARIES,
            FarmScreen.FINANCE,
            FarmScreen.TASKS,
            FarmScreen.REPORTS,
            FarmScreen.FARM_SETTINGS,
            FarmScreen.WEATHER,
            FarmScreen.ALERTS,
            FarmScreen.PROFILE_SECURITY
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        availableScreens.forEach { screen ->
            val isSelected = currentScreen == screen
            FilterChip(
                selected = isSelected,
                onClick = { viewModel.currentScreen.value = screen },
                label = {
                    Text(
                        text = "${screen.iconEmoji} ${screen.title}",
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = FarmGreenPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

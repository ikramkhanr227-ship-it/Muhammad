package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.FarmBottomNavigation
import com.example.ui.components.FarmModuleQuickScroll
import com.example.ui.components.FarmTopBar
import com.example.ui.screens.*
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FarmScreen
import com.example.ui.viewmodel.FarmViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                FarmApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmApp(
    viewModel: FarmViewModel = viewModel()
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    if (!isLoggedIn) {
        AuthScreen(viewModel = viewModel)
        return
    }

    Scaffold(
        topBar = {
            Column {
                FarmTopBar(viewModel = viewModel)
                FarmModuleQuickScroll(
                    viewModel = viewModel,
                    modifier = Modifier.background(Color.White)
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        },
        bottomBar = {
            FarmBottomNavigation(viewModel = viewModel)
        },
        containerColor = BackgroundLight
    ) { innerPadding ->
        Crossfade(
            targetState = currentScreen,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "ScreenCrossfade"
        ) { screen ->
            when (screen) {
                FarmScreen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                FarmScreen.ANIMALS -> AnimalScreen(viewModel = viewModel)
                FarmScreen.FEED -> FeedScreen(viewModel = viewModel)
                FarmScreen.EMPLOYEES -> EmployeeScreen(viewModel = viewModel)
                FarmScreen.ATTENDANCE -> AttendanceScreen(viewModel = viewModel)
                FarmScreen.SALARIES -> SalaryScreen(viewModel = viewModel)
                FarmScreen.TASKS -> TaskScreen(viewModel = viewModel)
                FarmScreen.MILK -> MilkScreen(viewModel = viewModel)
                FarmScreen.FINANCE -> FinanceScreen(viewModel = viewModel)
                FarmScreen.WEATHER -> WeatherScreen(viewModel = viewModel)
                FarmScreen.ALERTS -> AlertsScreen(viewModel = viewModel)
                FarmScreen.REPORTS -> ReportsScreen(viewModel = viewModel)
                FarmScreen.USER_MANAGEMENT -> UserManagementScreen(viewModel = viewModel)
                FarmScreen.FARM_SETTINGS -> FarmSettingsScreen(viewModel = viewModel)
                FarmScreen.PROFILE_SECURITY -> ProfileSecurityScreen(viewModel = viewModel)
            }
        }
    }
}

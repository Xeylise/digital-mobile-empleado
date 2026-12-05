package com.example.homework1.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.homework1.ui.theme.*

enum class MainDestination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    CASES("Cases", Icons.Default.Work),
    REPORTS("Reports", Icons.Default.Description),
    MORE("More", Icons.Default.MoreHoriz)
}

@Composable
fun MainScaffold(
    onLogout: () -> Unit
) {
    var currentDestination by rememberSaveable { mutableStateOf(MainDestination.HOME) }
    
    // Nested navigation state for Cases flow
    var casesNavigationState by rememberSaveable { mutableStateOf("LIST") } // LIST, DETAIL, REVIEW, SUBMITTED

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = WinArenaSurface,
                contentColor = WinArenaTextSecondary
            ) {
                MainDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination == destination,
                        onClick = { 
                            currentDestination = destination
                            if (destination == MainDestination.CASES) casesNavigationState = "LIST"
                        },
                        icon = { Icon(destination.icon, null) },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = WinArenaPrimary,
                            selectedTextColor = WinArenaPrimary,
                            unselectedIconColor = WinArenaTextSecondary,
                            unselectedTextColor = WinArenaTextSecondary,
                            indicatorColor = WinArenaPrimary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Surface(modifier = Modifier.padding(padding), color = WinArenaBackground) {
            when (currentDestination) {
                MainDestination.HOME -> HomeOverviewScreen(
                    onSearchClick = {
                        currentDestination = MainDestination.CASES
                        casesNavigationState = "LIST"
                    },
                    onReportsClick = {
                        currentDestination = MainDestination.REPORTS
                    },
                    onViewAllClick = {
                        currentDestination = MainDestination.CASES
                        casesNavigationState = "LIST"
                    }
                )
                MainDestination.CASES -> {
                    when (casesNavigationState) {
                        "LIST" -> CasesListScreen(onCaseClick = { casesNavigationState = "DETAIL" })
                        "DETAIL" -> CaseDetailScreen(
                            onBack = { casesNavigationState = "LIST" },
                            onReview = { casesNavigationState = "REVIEW" }
                        )
                        "REVIEW" -> ReviewVerificationScreen(
                            onBack = { casesNavigationState = "DETAIL" },
                            onSubmit = { casesNavigationState = "SUBMITTED" }
                        )
                        "SUBMITTED" -> DecisionSubmittedScreen(
                            onReturn = { casesNavigationState = "LIST" }
                        )
                    }
                }
                MainDestination.REPORTS -> ReportsScreen()
                MainDestination.MORE -> MoreOptionsScreen(onLogout = onLogout)
            }
        }
    }
}

@Composable
fun ReportsScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Reports & Analytics", color = Color.White)
    }
}

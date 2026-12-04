package edu.lemoyne.orchestrate.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.lemoyne.orchestrate.ui.detail.SongDetailScreen
import edu.lemoyne.orchestrate.ui.discover.DiscoverScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Discover stays in the back stack, so its list survives while Detail is open.
    fun selectTab(tab: Screen.Tab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tab.isSelected(currentRoute),
                        onClick = { selectTab(tab) },
                        icon = {
                            Icon(
                                painter = painterResource(tab.icon),
                                contentDescription = tab.label,
                                // Icon colors
                                tint = Color.Unspecified,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Discover.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.Discover.route) {
                DiscoverScreen(onSongSelected = { selectTab(Screen.Detail) })
            }
            composable(Screen.Detail.route) {
                SongDetailScreen(onNavigateToDiscover = { selectTab(Screen.Discover) })
            }
        }
    }
}

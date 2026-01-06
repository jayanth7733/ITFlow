package com.itflow.app.ui.screens.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// Admin Bottom navigation items
sealed class AdminBottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : AdminBottomNavItem("admin_home_content", "Home", Icons.Default.Home)
    object Analytics : AdminBottomNavItem("admin_analytics_content", "Analytics", Icons.Default.BarChart)
    object Inventory : AdminBottomNavItem("admin_inventory_content", "Inventory", Icons.Default.Inventory)
    object Tenders : AdminBottomNavItem("admin_tenders_content", "Tenders", Icons.Default.Gavel)
    object Profile : AdminBottomNavItem("admin_profile_content", "Profile", Icons.Default.Person)
}

@Composable
fun AdminMainScreen(
    mainNavController: NavController
) {
    val bottomNavItems = listOf(
        AdminBottomNavItem.Home,
        AdminBottomNavItem.Analytics,
        AdminBottomNavItem.Inventory,
        AdminBottomNavItem.Tenders,
        AdminBottomNavItem.Profile
    )
    
    // Nested nav controller for bottom nav content
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = AdminBottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AdminBottomNavItem.Home.route) {
                AdminHomeContent(mainNavController)
            }
            composable(AdminBottomNavItem.Analytics.route) {
                AdminAnalyticsScreen(mainNavController)
            }
            composable(AdminBottomNavItem.Inventory.route) {
                AdminInventoryScreen(mainNavController)
            }
            composable(AdminBottomNavItem.Tenders.route) {
                AdminTendersScreen(mainNavController)
            }
            composable(AdminBottomNavItem.Profile.route) {
                AdminProfileScreen(mainNavController)
            }
        }
    }
}

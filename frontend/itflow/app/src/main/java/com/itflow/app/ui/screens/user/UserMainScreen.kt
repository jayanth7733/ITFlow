package com.itflow.app.ui.screens.user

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

// Bottom navigation items
sealed class UserBottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : UserBottomNavItem("user_home_content", "Home", Icons.Default.Home)
    object Explore : UserBottomNavItem("user_explore_content", "Explore", Icons.Default.Search)
    object Bookings : UserBottomNavItem("user_bookings_content", "Bookings", Icons.Default.Event)
    object Support : UserBottomNavItem("user_support_content", "Support", Icons.Default.SupportAgent)
    object Profile : UserBottomNavItem("user_profile_content", "Profile", Icons.Default.Person)
}

@Composable
fun UserMainScreen(
    mainNavController: NavController
) {
    val bottomNavItems = listOf(
        UserBottomNavItem.Home,
        UserBottomNavItem.Explore,
        UserBottomNavItem.Bookings,
        UserBottomNavItem.Support,
        UserBottomNavItem.Profile
    )
    
    // Nested nav controller for bottom nav content
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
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
            startDestination = UserBottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(UserBottomNavItem.Home.route) {
                UserHomeContent(mainNavController)
            }
            composable(UserBottomNavItem.Explore.route) {
                UserRentDevicesScreen(mainNavController)
            }
            composable(UserBottomNavItem.Bookings.route) {
                UserMyRentalsScreen(mainNavController)
            }
            composable(UserBottomNavItem.Support.route) {
                UserSupportScreen(mainNavController)
            }
            composable(UserBottomNavItem.Profile.route) {
                UserProfileScreen(mainNavController)
            }
        }
    }
}

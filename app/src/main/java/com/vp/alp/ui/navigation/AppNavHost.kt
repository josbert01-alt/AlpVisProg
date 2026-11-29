package com.vp.alp.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.vp.alp.ui.comingsoon.ComingSoonScreen
import com.vp.alp.ui.home.HomeScreen

/** Satu tombol di bottom navigation. */
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: Any,
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Filled.Home, HomeRoute),
    BottomNavItem("Search", Icons.Filled.Search, SearchRoute),
    BottomNavItem("Progress", Icons.AutoMirrored.Filled.TrendingUp, ProgressRoute),
    BottomNavItem("Profile", Icons.Filled.Person, ProfileRoute),
)

/** Satu-satunya tempat NavController dipegang. Screen hanya menerima callback. */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // bottom bar hanya muncul di 4 halaman utama (tidak muncul di Course Class, dll)
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hasRoute(item.route::class) == true
    }

    Scaffold(
        // insets (status bar) diurus Scaffold milik masing-masing screen
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute(item.route::class) == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    // supaya tidak menumpuk halaman yang sama berkali-kali
                                    popUpTo(HomeRoute) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LoginRoute,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            //login
            composable<LoginRoute> {
                LoginScreen(
                    onSignUpClick = {
                        navController.navigate(SignUpRoute)
                    },
                    onLoginSuccess = {
                        navController.navigate(HomeRoute) {
                            popUpTo<LoginRoute> {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<SignUpRoute> {
                SignUpScreen(
                    onLoginClick = {
                        navController.popBackStack()
                    },
                    onRegisterSuccess = {
                        navController.popBackStack()
                    }
                )
            }


            //home
            composable<HomeRoute> {
                HomeScreen(
                    onCourseClick = { courseId -> navController.navigate(CourseClassRoute(courseId)) },
                )
            }
            composable<SearchRoute> {
                ComingSoonScreen(title = "Search")
            }
            composable<ProgressRoute> {
                ComingSoonScreen(title = "My Progress")
            }
            composable<ProfileRoute> {
                ComingSoonScreen(title = "My Profile")
            }
            composable<CourseClassRoute> { entry ->
                val route = entry.toRoute<CourseClassRoute>()
                ComingSoonScreen(
                    title = "Course Class #${route.courseId}",
                    onBackClick = { navController.navigateUp() },
                )
            }
        }
    }
}

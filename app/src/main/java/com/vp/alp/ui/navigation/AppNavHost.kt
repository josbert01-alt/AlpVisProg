package com.vp.alp.ui.navigation

import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.vp.alp.ui.feedback.FeedbackScreen
import com.vp.alp.ui.home.HomeScreen
import com.vp.alp.ui.loginRegister.LoginScreen
import com.vp.alp.ui.loginRegister.SignUpScreen
import com.vp.alp.domain.model.Course
import com.vp.alp.ui.search.SearchScreen
import com.vp.alp.ui.profile.EditProfileScreen
import com.vp.alp.ui.profile.ProfileScreen
import com.vp.alp.ui.progress.ProgressScreen
import com.vp.alp.ui.topic.TopicScreen
import com.vp.alp.viewmodels.AuthAction
import com.vp.alp.viewmodels.AuthUiState
import com.vp.alp.viewmodels.AuthViewModel
import com.vp.alp.ui.page.PageScreen
import com.vp.alp.ui.page.PageViewModel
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
fun AppNavHost(

) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // bottom bar hanya muncul di 4 halaman utama (tidak muncul di Course Class, dll)
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hasRoute(item.route::class) == true
    }

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authUiState by authViewModel.uiState.collectAsState()
    val pembuatId by authViewModel.pembuatId.collectAsState()

    Scaffold(

        // insets (status bar) diurus Scaffold milik masing-masing screen
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar (
                    containerColor = Color.White // warna background navigasi bawah
                ) {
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
                            icon = { Icon(item.icon, contentDescription = item.label,
                                tint = Color(0xff2a5835)) },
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

                // Amati hasil proses login
                LaunchedEffect(authUiState) {
                    if (authUiState is AuthUiState.Success &&
                        (authUiState as AuthUiState.Success).action == AuthAction.LOGIN
                    ) {
                        navController.navigate(HomeRoute) {
                            popUpTo<LoginRoute> {
                                inclusive = true
                            }
                        }

                        authViewModel.resetState()
                    }
                }

                LoginScreen(
                    onSignUpClick = {
                        authViewModel.resetState()
                        navController.navigate(SignUpRoute)
                    },

                    onLoginClick = { email, password ->
                        authViewModel.login(email, password)
                    },

                    isLoading = authUiState is AuthUiState.Loading,
                    errorMessage = (authUiState as? AuthUiState.Error)?.message
                )
            }
            // yg register
            composable<SignUpRoute> {

                // Amati hasil proses registrasi
                LaunchedEffect(authUiState) {
                    if (
                        authUiState is AuthUiState.Success &&
                        (authUiState as AuthUiState.Success).action == AuthAction.REGISTER
                    ) {
                        authViewModel.resetState()
                        navController.popBackStack()
                    }
                }

                SignUpScreen(
                    onLoginClick = {
                        authViewModel.resetState()
                        navController.popBackStack()
                    },

                    onRegisterClick = { nama, email, password ->
                        authViewModel.register(nama, email, password)
                    },
                    isLoading = authUiState is AuthUiState.Loading,
                    errorMessage = (authUiState as? AuthUiState.Error)?.message
                )
            }

            //home
            composable<HomeRoute> {
                HomeScreen(
                    pembuatId = pembuatId ?: 0,
                    onCourseClick = { course ->
                        navController.navigate(
                            TopicRoute(
                                courseId = course.id,
                                courseName = course.judul,
                                courseDeskripsi = course.deskripsi,
                                courseGambarUrl = course.gambarUrl,
                            )
                        )
                    },               )
            }
            composable<SearchRoute> {
                SearchScreen(
                    onCourseClick = { course -> navController.bukaCourse(course) },
                )
            }
            composable<ProgressRoute> {
                ProgressScreen(
                    onCourseClick = { course -> navController.bukaCourse(course) },
                )
            }
            composable<ProfileRoute> {
                ProfileScreen(
                    onEditClick = { navController.navigate(EditProfileRoute) },
                    onLogout = {
                        navController.navigate(LoginRoute) {
                            // buang semua halaman, supaya tombol back tidak kembali ke Profile
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onCourseClick = { course -> navController.bukaCourse(course) },
                )
            }
            composable<EditProfileRoute> {
                EditProfileScreen(
                    onBackClick = { navController.navigateUp() },
                )
            }

            composable<TopicRoute> { entry ->
                val route = entry.toRoute<TopicRoute>()

                TopicScreen(
                    courseId = route.courseId,
                    courseName = route.courseName,
                    courseDeskripsi = route.courseDeskripsi,
                    courseGambarUrl = route.courseGambarUrl,
                    onBackClick = {
                        navController.navigateUp()
                    },
                    onFeedbackClick = { topicId ->
                        navController.navigate(FeedbackRoute(topikId = topicId))
                    },
                    onTopicClick = { topicId, topicTitle ->
                        navController.navigate(
                            PageRoute(
                                topikId = topicId,
                                topicTitle = topicTitle
                            )
                        )
                    }
                )
            }
            composable<PageRoute> { entry ->
                val route = entry.toRoute<PageRoute>()
                val viewModel: PageViewModel = viewModel(factory = PageViewModel.Factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(route.topikId) {
                    viewModel.loadPages(route.topikId)
                }

                PageScreen(
                    topicTitle = route.topicTitle,
                    pages = uiState.pages,
                    currentIndex = uiState.currentIndex,
                    isOwner = uiState.isOwner,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onRetry = {
                        viewModel.loadPages(route.topikId)
                    },
                    onBack = {
                        navController.navigateUp()
                    },
                    onPrevious = {
                        viewModel.previousPage()
                    },
                    onNext = {
                        viewModel.nextPage()
                    },
                    onSavePage = { selectedPage, title, desc, imageUri ->
                        val resolver = context.contentResolver
                        if (selectedPage == null) {
                            viewModel.createPage(
                                judul = title,
                                isi = desc,
                                contentResolver = resolver,
                                gambarUri = imageUri,
                                topikId = route.topikId
                            )
                        } else {
                            viewModel.updatePage(
                                page = selectedPage,
                                judul = title,
                                isi = desc,
                                contentResolver = resolver,
                                gambarUri = imageUri,
                                topikId = route.topikId
                            )
                        }
                    },
                    onDeletePage = { page ->
                        viewModel.deletePage(
                            page = page,
                            topikId = route.topikId
                        )
                    }
                )
            }
            composable<FeedbackRoute> { entry ->
                // Bongkar isi tiket (ambil topikId yang dikirim)
                val route = entry.toRoute<FeedbackRoute>()

                // Panggil screen-nya sambil menyetor topikId
                FeedbackScreen(
                    pembuatId = pembuatId ?: 0,
                    topikId = route.topikId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/** Buka halaman Topic dari sebuah course. Dipakai Search, Profile, dan Progress. */
private fun NavController.bukaCourse(course: Course) {
    navigate(
        TopicRoute(
            courseId = course.id,
            courseName = course.judul,
            courseDeskripsi = course.deskripsi,
            courseGambarUrl = course.gambarUrl,
        )
    )
}

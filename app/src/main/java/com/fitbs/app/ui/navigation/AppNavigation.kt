package com.fitbs.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fitbs.app.FitBSApp
import com.fitbs.app.ui.components.FitBSBackTopBar
import com.fitbs.app.ui.components.FitBSLogoMark
import com.fitbs.app.ui.screens.alarms.AlarmsScreen
import com.fitbs.app.ui.screens.auth.AuthViewModel
import com.fitbs.app.ui.screens.auth.LoginScreen
import com.fitbs.app.ui.screens.auth.RegisterScreen
import com.fitbs.app.ui.screens.auth.SessionRestoreState
import com.fitbs.app.ui.screens.dashboard.DashboardScreen
import com.fitbs.app.ui.screens.nutrition.NutritionScreen
import com.fitbs.app.ui.screens.profile.ProfileScreen
import com.fitbs.app.ui.screens.progress.ProgressScreen
import com.fitbs.app.ui.screens.schedule.ScheduleScreen
import com.fitbs.app.ui.screens.training.ActiveWorkoutScreen
import com.fitbs.app.ui.screens.training.ExerciseDetailScreen
import com.fitbs.app.ui.screens.training.TrainingScreen
import com.fitbs.app.ui.screens.training.TrainingViewModel
import com.fitbs.app.ui.theme.BlackDeep
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary

sealed class BottomDest(val route: String, val label: String, val icon: ImageVector) {
    data object Home : BottomDest("home", "Inicio", Icons.Filled.Home)
    data object Nutrition : BottomDest("nutrition", "Alimentación", Icons.Filled.Restaurant)
    data object Training : BottomDest("training", "Entrenamiento", Icons.Filled.FitnessCenter)
    data object Progress : BottomDest("progress", "Progreso", Icons.AutoMirrored.Filled.ShowChart)
    data object Profile : BottomDest("profile", "Perfil", Icons.Filled.Person)
}

private val bottomItems = listOf(
    BottomDest.Home,
    BottomDest.Nutrition,
    BottomDest.Training,
    BottomDest.Progress,
    BottomDest.Profile
)

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SCHEDULE = "schedule"
    const val ALARMS = "alarms"
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val ACTIVE_WORKOUT = "active_workout/{routineId}"

    fun exerciseDetail(exerciseId: Long): String = "exercise_detail/$exerciseId"
    fun activeWorkout(routineId: Long): String = "active_workout/$routineId"
}

@Composable
private fun SessionRestoreSplash(visible: Boolean, compact: Boolean = false) {
    val transition = rememberInfiniteTransition(label = "restoreSplash")
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val glow by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(350)),
        exit = fadeOut(animationSpec = tween(350))
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = BlackDeep) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OrangePrimary.copy(alpha = glow * 0.35f),
                                BlackDeep
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        FitBSLogoMark(modifier = Modifier.size(132.dp))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "FITBS",
                        style = FitBSType.Wordmark,
                        color = OrangePrimary
                    )
                    if (!compact) {
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "Preparando tu espacio...",
                            style = FitBSType.BodyEmphasis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FitBSAppRoot(
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val context = LocalContext.current
    val app = context.applicationContext as FitBSApp
    val isLoggedIn by app.container.userPreferences.isLoggedInFlow.collectAsState(initial = null)
    val restorePhase by authViewModel.sessionRestoreState.collectAsState()
    val navController = rememberNavController()

    if (restorePhase is SessionRestoreState.Checking || isLoggedIn == null) {
        Surface(modifier = Modifier.fillMaxSize(), color = BlackDeep) {}
        return
    }

    val loggedIn = isLoggedIn == true

    if (restorePhase is SessionRestoreState.ShowRestoreSplash && loggedIn) {
        SessionRestoreSplash(visible = true)
        return
    }

    if (!loggedIn) {
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
        }
    } else {
        val trainingViewModel: TrainingViewModel = viewModel(factory = TrainingViewModel.Factory)
        val trainingState by trainingViewModel.uiState.collectAsState()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val showBottomBar = bottomItems.any { it.route == currentDestination?.route }

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, style = FitBSType.NavLabel) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedTextColor = OrangePrimary,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = OrangePrimary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomDest.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomDest.Home.route) {
                    DashboardScreen(
                        onNavigateToNutrition = { navController.navigate(BottomDest.Nutrition.route) },
                        onNavigateToTraining = { navController.navigate(BottomDest.Training.route) },
                        onNavigateToProgress = { navController.navigate(BottomDest.Progress.route) },
                        onNavigateToSchedule = { navController.navigate(Routes.SCHEDULE) },
                        onNavigateToProfile = { navController.navigate(BottomDest.Profile.route) }
                    )
                }
                composable(BottomDest.Nutrition.route) { NutritionScreen() }
                composable(BottomDest.Training.route) {
                    TrainingScreen(
                        viewModel = trainingViewModel,
                        onStartActiveWorkout = { routine ->
                            navController.navigate(Routes.activeWorkout(routine.id))
                        },
                        onOpenExerciseDetail = { id -> navController.navigate(Routes.exerciseDetail(id)) }
                    )
                }
                composable(
                    route = Routes.EXERCISE_DETAIL,
                    arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
                ) { entry ->
                    val exerciseId = entry.arguments?.getLong("exerciseId") ?: 0L
                    ExerciseDetailScreen(
                        exerciseId = exerciseId,
                        onBack = { navController.popBackStack() },
                        trainingViewModel = trainingViewModel,
                        onStartRest = trainingViewModel::startRest
                    )
                }
                composable(
                    route = Routes.ACTIVE_WORKOUT,
                    arguments = listOf(navArgument("routineId") { type = NavType.LongType })
                ) { entry ->
                    val routineId = entry.arguments?.getLong("routineId") ?: 0L
                    val routineWithExercises = trainingState.routines.find { it.routine.id == routineId }
                    if (routineWithExercises != null) {
                        ActiveWorkoutScreen(
                            routine = routineWithExercises.routine,
                            exercises = routineWithExercises.exercises,
                            onFinishWorkout = { _ ->
                                trainingViewModel.finishSession()
                                navController.popBackStack()
                            },
                            onCancel = { navController.popBackStack() }
                        )
                    } else {
                        navController.popBackStack()
                    }
                }
                composable(BottomDest.Progress.route) { ProgressScreen() }
                composable(BottomDest.Profile.route) {
                    ProfileScreen(
                        onOpenSchedule = { navController.navigate(Routes.SCHEDULE) },
                        onOpenAlarms = { navController.navigate(Routes.ALARMS) },
                        onLogout = { authViewModel.logout() }
                    )
                }
                composable(Routes.SCHEDULE) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        FitBSBackTopBar(
                            title = "Agenda semanal",
                            onBack = { navController.popBackStack() }
                        )
                        Box(modifier = Modifier.weight(1f)) { ScheduleScreen() }
                    }
                }
                composable(Routes.ALARMS) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        FitBSBackTopBar(
                            title = "Recordatorios",
                            onBack = { navController.popBackStack() }
                        )
                        Box(modifier = Modifier.weight(1f)) { AlarmsScreen() }
                    }
                }
            }
        }
    }
}

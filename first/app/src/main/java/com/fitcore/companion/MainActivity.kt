package com.fitcore.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitcore.companion.data.model.PortalAccountType
import com.fitcore.companion.ui.components.ChangePasswordDialog
import com.fitcore.companion.ui.screens.AuthScreen
import com.fitcore.companion.ui.screens.ExploreScreen
import com.fitcore.companion.ui.screens.HealthCoachScreen
import com.fitcore.companion.ui.screens.OverviewScreen
import com.fitcore.companion.ui.screens.PlansScheduleScreen
import com.fitcore.companion.ui.screens.ProgressAiScreen
import com.fitcore.companion.ui.screens.WorkoutsScreen
import com.fitcore.companion.ui.theme.FitCoreCard
import com.fitcore.companion.ui.theme.FitCoreCharcoal
import com.fitcore.companion.ui.theme.FitCoreCrimson
import com.fitcore.companion.ui.theme.FitCoreMutedGray
import com.fitcore.companion.ui.theme.FitCoreTextPrimary
import com.fitcore.companion.ui.theme.FitCoreTheme
import com.fitcore.companion.ui.viewmodel.FitCoreViewModel
import kotlinx.coroutines.launch

private enum class FitCoreRoute(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Default.Home),
    PLANS("Plans", Icons.Default.CalendarMonth),
    WORKOUTS("Workouts", Icons.Default.FitnessCenter),
    PROGRESS("Progress", Icons.Default.TrendingUp),
    COACH("Coach", Icons.Default.AutoAwesome),
    EXPLORE("Explore", Icons.Default.Explore)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitCoreTheme {
                FitCoreRoot()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitCoreRoot(viewModel: FitCoreViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var guestExplore by remember { mutableStateOf(false) }
    var currentRoute by remember { mutableStateOf(FitCoreRoute.OVERVIEW) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (!state.isSignedIn && !guestExplore) {
        AuthScreen(
            isLoading = state.isAuthLoading,
            errorMessage = state.authError,
            onSignInEmail = { email, password, portalType ->
                viewModel.signInWithEmail(email, password, portalType)
            },
            onSignUpWebsiteUser = { name, email, password ->
                viewModel.signUpWebsiteUser(name, email, password)
            },
            onGoogleSignIn = { ctx, portalType ->
                viewModel.signInWithGoogle(ctx, portalType)
            },
            onOpenPublicExplore = {
                guestExplore = true
                currentRoute = FitCoreRoute.EXPLORE
            }
        )
        return
    }

    val isMember = state.isSignedIn && state.portalType == PortalAccountType.MEMBER
    val visibleTabs = if (isMember) {
        listOf(
            FitCoreRoute.OVERVIEW,
            FitCoreRoute.PLANS,
            FitCoreRoute.WORKOUTS,
            FitCoreRoute.PROGRESS,
            FitCoreRoute.COACH
        )
    } else {
        listOf(FitCoreRoute.EXPLORE, FitCoreRoute.COACH)
    }

    if (currentRoute !in visibleTabs && currentRoute != FitCoreRoute.EXPLORE) {
        currentRoute = visibleTabs.first()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = FitCoreCard) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("FITCORE", color = FitCoreCrimson, fontWeight = FontWeight.Bold)
                    Text(
                        text = state.member?.email ?: state.websiteUser?.email ?: "Guest Explorer",
                        color = FitCoreMutedGray
                    )
                }
                NavigationDrawerItem(
                    label = { Text("Explore Gym & Shop") },
                    selected = currentRoute == FitCoreRoute.EXPLORE,
                    onClick = {
                        currentRoute = FitCoreRoute.EXPLORE
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = FitCoreCrimson.copy(alpha = 0.16f),
                        selectedTextColor = FitCoreTextPrimary,
                        unselectedTextColor = FitCoreMutedGray
                    )
                )
            }
        }
    ) {
        Scaffold(
            containerColor = FitCoreCharcoal,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (currentRoute == FitCoreRoute.EXPLORE) "FITCORE EXPLORE" else "FITCORE",
                            color = FitCoreTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = FitCoreCharcoal),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Explore, contentDescription = "Explore", tint = FitCoreCrimson)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            if (state.isSignedIn) viewModel.signOut()
                            guestExplore = false
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = FitCoreMutedGray)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = FitCoreCard) {
                    visibleTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab,
                            onClick = { currentRoute = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FitCoreCrimson,
                                selectedTextColor = FitCoreCrimson,
                                unselectedIconColor = FitCoreMutedGray,
                                unselectedTextColor = FitCoreMutedGray,
                                indicatorColor = FitCoreCrimson.copy(alpha = 0.14f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentRoute) {
                    FitCoreRoute.OVERVIEW -> OverviewScreen(
                        member = state.member,
                        subscriptions = state.subscriptions,
                        trainers = state.trainers,
                        schedules = state.schedules,
                        workoutPlans = state.workoutPlans,
                        notifications = state.notifications,
                        onOpenChangePassword = { showPasswordDialog = true }
                    )

                    FitCoreRoute.PLANS -> PlansScheduleScreen(
                        subscriptions = state.subscriptions,
                        schedules = state.schedules,
                        attendance = state.attendance,
                        payments = state.payments
                    )

                    FitCoreRoute.WORKOUTS -> WorkoutsScreen(workoutPlans = state.workoutPlans)

                    FitCoreRoute.PROGRESS -> ProgressAiScreen(
                        progressRecords = state.progressRecords,
                        aiPlanLoading = state.aiPlanLoading,
                        aiPlanError = state.aiPlanError,
                        aiPlanResult = state.aiPlanResult,
                        onEstimatePlan = { goal, targetWeight, days, level, notes ->
                            viewModel.estimateFitnessPlan(goal, targetWeight, days, level, notes)
                        }
                    )

                    FitCoreRoute.COACH -> HealthCoachScreen(
                        messages = state.coachMessages,
                        isLoading = state.coachLoading,
                        errorMessage = state.coachError,
                        onSendMessage = { viewModel.sendCoachMessage(it) }
                    )

                    FitCoreRoute.EXPLORE -> ExploreScreen(
                        facilities = state.facilities,
                        classes = state.classes,
                        trainers = state.trainers,
                        shopProducts = state.shopProducts,
                        announcements = state.announcements
                    )
                }
            }
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            isLoading = state.passwordUpdateLoading,
            statusMessage = state.passwordUpdateMessage,
            onDismiss = { showPasswordDialog = false },
            onSubmit = { newPwd -> viewModel.updatePassword(newPwd) }
        )
    }
}

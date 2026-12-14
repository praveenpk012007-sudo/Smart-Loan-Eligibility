package com.example

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.authStateFlow
import com.example.auth.signOutGoogleAccount
import com.example.data.local.AppDatabase
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.ThemePreference
import com.example.data.repository.LoanCheckRepository
import com.example.ui.navigation.Routes
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InputWizardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.SaferOptionScreen
import com.example.ui.screens.StressTestScreen
import com.example.ui.theme.SmartLoanTheme
import com.example.ui.viewmodel.LoanCheckerViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    NavTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(Routes.HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History)
)

private val analysisTabs = listOf(
    NavTab(Routes.RESULT, "Result", Icons.Rounded.Assessment, Icons.Outlined.Assessment),
    NavTab(Routes.STRESS_TEST, "Stress Test", Icons.AutoMirrored.Rounded.TrendingUp, Icons.AutoMirrored.Outlined.TrendingUp),
    NavTab(Routes.SAFER_OPTION, "Safer", Icons.Rounded.AutoFixHigh, Icons.Outlined.AutoFixHigh),
    NavTab(Routes.COMPARE, "Compare", Icons.Rounded.Balance, Icons.Outlined.Balance)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = AppPreferences(applicationContext)
        setContent {
            val themePreference by preferences.themePreference
                .collectAsStateWithLifecycle(initialValue = ThemePreference.SYSTEM)

            val useDarkTheme = when (themePreference) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            LaunchedEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            SmartLoanTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuthGatedRoot(themePreference = themePreference)
                }
            }
        }
    }
}

@Composable
private fun AuthGatedRoot(themePreference: ThemePreference) {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates currentUser automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedSmartLoanContent(
                user = user,
                themePreference = themePreference
            )
        }
    }
}

@Composable
private fun AuthenticatedSmartLoanContent(
    user: FirebaseUser,
    themePreference: ThemePreference
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LoanCheckerViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val dao = AppDatabase.getInstance(app).loanCheckDao()
                LoanCheckerViewModel(
                    repository = LoanCheckRepository(dao),
                    preferences = AppPreferences(app),
                    currentUserId = user.uid
                )
            }
        }
    )

    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val completed = onboardingCompleted ?: return

    SmartLoanApp(
        user = user,
        viewModel = viewModel,
        startDestination = if (completed) Routes.HOME else Routes.ONBOARDING,
        themePreference = themePreference,
        onSignOut = {
            signOutGoogleAccount(
                credentialManager = credentialManager,
                scope = scope
            )
        }
    )
}

@Composable
private fun SmartLoanApp(
    user: FirebaseUser,
    viewModel: LoanCheckerViewModel,
    startDestination: String,
    themePreference: ThemePreference,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val latestCheck by viewModel.latestCheck.collectAsStateWithLifecycle()
    val savedChecks by viewModel.savedChecks.collectAsStateWithLifecycle()
    val wizardState by viewModel.wizardState.collectAsStateWithLifecycle()
    val activeInput by viewModel.activeInput.collectAsStateWithLifecycle()
    val evaluationResult by viewModel.evaluationResult.collectAsStateWithLifecycle()
    val stressScenario by viewModel.stressScenario.collectAsStateWithLifecycle()
    val stressResult by viewModel.stressTestResult.collectAsStateWithLifecycle()
    val saferOptions by viewModel.saferOptions.collectAsStateWithLifecycle()
    val sampleOffers by viewModel.sampleOffers.collectAsStateWithLifecycle()

    val isMainTabRoute = currentRoute == Routes.HOME || currentRoute == Routes.HISTORY
    val isAnalysisRoute = currentRoute in setOf(
        Routes.RESULT,
        Routes.STRESS_TEST,
        Routes.SAFER_OPTION,
        Routes.COMPARE
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        val activeTabs = when {
            isMainTabRoute -> mainTabs
            isAnalysisRoute -> analysisTabs
            else -> emptyList()
        }

        val bottomBarComposable: @Composable () -> Unit = {
            if (!useNavRail && activeTabs.isNotEmpty()) {
                AppBottomNavBar(
                    tabs = activeTabs,
                    currentRoute = currentRoute,
                    onSelectTab = { targetRoute ->
                        navigateTab(navController, targetRoute, isAnalysisRoute)
                    }
                )
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && activeTabs.isNotEmpty()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    activeTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(navController, tab.route, isAnalysisRoute) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.secondary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.weight(1f)
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onFinish = {
                            viewModel.completeOnboarding()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        userDisplayName = user.displayName,
                        userEmail = user.email,
                        latestCheck = latestCheck,
                        recentChecks = savedChecks,
                        themePreference = themePreference,
                        onCycleTheme = { viewModel.cycleThemePreference(themePreference) },
                        onReplayOnboarding = {
                            navController.navigate(Routes.ONBOARDING)
                        },
                        onSignOut = onSignOut,
                        onNewCheckClick = {
                            viewModel.startNewCheck()
                            navController.navigate(Routes.INPUT)
                        },
                        onOpenCheckResult = { check ->
                            viewModel.openSavedCheck(check)
                            navController.navigate(Routes.RESULT)
                        },
                        onOpenCheckStressTest = { check ->
                            viewModel.openSavedCheck(check)
                            navController.navigate(Routes.RESULT)
                            navigateTab(navController, Routes.STRESS_TEST, isAnalysis = true)
                        },
                        onViewAllHistory = {
                            navigateTab(navController, Routes.HISTORY, isAnalysis = false)
                        },
                        bottomBar = bottomBarComposable
                    )
                }

                composable(Routes.INPUT) {
                    InputWizardScreen(
                        state = wizardState,
                        onMonthlyIncomeChanged = viewModel::onMonthlyIncomeChanged,
                        onEmploymentTypeSelected = viewModel::onEmploymentTypeSelected,
                        onCreditScoreChanged = viewModel::onCreditScoreChanged,
                        onExistingEmisChanged = viewModel::onExistingEmisChanged,
                        onMonthlyExpensesChanged = viewModel::onMonthlyExpensesChanged,
                        onSavingsChanged = viewModel::onSavingsChanged,
                        onLoanTypeSelected = viewModel::onLoanTypeSelected,
                        onLoanAmountChanged = viewModel::onLoanAmountChanged,
                        onInterestRateChanged = viewModel::onInterestRateChanged,
                        onTenureMonthsChanged = viewModel::onTenureMonthsChanged,
                        onBackStep = viewModel::goToPreviousStep,
                        onNextStep = viewModel::validateAndAdvanceStep,
                        onSubmit = {
                            viewModel.validateAndSubmitLoanCheck {
                                navController.navigate(Routes.RESULT) {
                                    popUpTo(Routes.INPUT) { inclusive = true }
                                }
                            }
                        },
                        onNavigateBackHome = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.RESULT) {
                    ResultScreen(
                        input = activeInput,
                        result = evaluationResult,
                        onNavigateBack = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        onEditInputs = { input ->
                            viewModel.prefillWizardFromInput(input)
                            navController.navigate(Routes.INPUT)
                        },
                        onOpenStressTest = {
                            navigateTab(navController, Routes.STRESS_TEST, isAnalysis = true)
                        },
                        onOpenSaferOption = {
                            navigateTab(navController, Routes.SAFER_OPTION, isAnalysis = true)
                        },
                        onOpenCompare = {
                            navigateTab(navController, Routes.COMPARE, isAnalysis = true)
                        },
                        bottomBar = bottomBarComposable
                    )
                }

                composable(Routes.STRESS_TEST) {
                    StressTestScreen(
                        input = activeInput,
                        scenario = stressScenario,
                        stressResult = stressResult,
                        onUpdateScenario = viewModel::updateStressScenario,
                        onResetScenario = viewModel::resetStressScenario,
                        onNavigateBack = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        bottomBar = bottomBarComposable
                    )
                }

                composable(Routes.SAFER_OPTION) {
                    SaferOptionScreen(
                        input = activeInput,
                        originalResult = evaluationResult,
                        saferOptions = saferOptions,
                        onNavigateBack = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        bottomBar = bottomBarComposable
                    )
                }

                composable(Routes.COMPARE) {
                    CompareScreen(
                        input = activeInput,
                        offers = sampleOffers,
                        onNavigateBack = {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        },
                        bottomBar = bottomBarComposable
                    )
                }

                composable(Routes.HISTORY) {
                    HistoryScreen(
                        checks = savedChecks,
                        onOpenCheck = { check ->
                            viewModel.openSavedCheck(check)
                            navController.navigate(Routes.RESULT)
                        },
                        onDeleteCheck = viewModel::deleteSavedCheck,
                        onClearAll = viewModel::clearAllHistory,
                        onNewCheckClick = {
                            viewModel.startNewCheck()
                            navController.navigate(Routes.INPUT)
                        },
                        bottomBar = bottomBarComposable
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBottomNavBar(
    tabs: List<NavTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 0.dp
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

private fun navigateTab(
    navController: NavHostController,
    targetRoute: String,
    isAnalysis: Boolean
) {
    val popTarget = if (isAnalysis) Routes.RESULT else Routes.HOME
    navController.navigate(targetRoute) {
        popUpTo(popTarget) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

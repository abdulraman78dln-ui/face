package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AppEvent
import com.example.ui.MainViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VideoResultScreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.PhotoMotionTheme
import com.example.ui.theme.RoseError
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private object Routes {
    const val HOME = "home"
    const val CREATE = "create"
    const val GALLERY = "gallery"
    const val CREDITS = "credits"
    const val PROFILE = "profile"
    const val AUTH = "auth"
    const val ADMIN = "admin"
    const val RESULT = "result/{videoId}"
    fun resultRoute(videoId: String) = "result/$videoId"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_TABS = listOf(
    NavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(Routes.CREATE, "Create", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
    NavTab(Routes.GALLERY, "Gallery", Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary),
    NavTab(Routes.CREDITS, "Credits", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    NavTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoMotionTheme {
                PhotoMotionApp()
            }
        }
    }
}

@Composable
fun PhotoMotionApp() {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel(factory = MainViewModel.provideFactory(context))
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val userVideos by viewModel.userVideos.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val appStats by viewModel.appStats.collectAsStateWithLifecycle()
    val integrations by viewModel.apiIntegrations.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AppEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is AppEvent.OpenVideoResult -> {
                    navController.navigate(Routes.resultRoute(event.videoId))
                }
                is AppEvent.LaunchShareIntent -> {
                    context.startActivity(event.intent)
                }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainChrome = currentRoute in MAIN_TABS.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurfaceHigh,
                        contentColor = TextPrimary,
                        actionColor = SoftViolet
                    )
                }
            },
            bottomBar = {
                if (showMainChrome && !useRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = SoftViolet,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricViolet.copy(alpha = 0.28f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showMainChrome && useRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                modifier = Modifier.testTag("rail_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = SoftViolet,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricViolet.copy(alpha = 0.28f)
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                user = currentUser,
                                recentVideos = userVideos,
                                canClaimDaily = currentUser?.let { viewModel.canClaimDaily(it) } ?: false,
                                aiStatusNotice = viewModel.aiStatusNotice,
                                onUploadClick = { navigateTab(Routes.CREATE) },
                                onOpenGeneratorWithMode = { mode ->
                                    viewModel.updateMotionMode(mode)
                                    navigateTab(Routes.CREATE)
                                },
                                onVideoClick = { id -> navController.navigate(Routes.resultRoute(id)) },
                                onViewGallery = { navigateTab(Routes.GALLERY) },
                                onCreditsClick = { navigateTab(Routes.CREDITS) },
                                onClaimDaily = { viewModel.claimDailyCredits() },
                                onProfileClick = { navigateTab(Routes.PROFILE) }
                            )
                        }

                        composable(Routes.CREATE) {
                            CreateScreen(
                                draft = draft,
                                creditsBalance = currentUser?.creditsBalance ?: 0,
                                aiStatusNotice = viewModel.aiStatusNotice,
                                onPhotoPicked = { uri -> viewModel.onPhotoPicked(context, uri) },
                                onUseSamplePhoto = { ref, prompt, mode ->
                                    viewModel.useSamplePhoto(ref, prompt, mode)
                                },
                                onRemovePhoto = viewModel::removePhoto,
                                onTitleChange = viewModel::updateTitle,
                                onPromptChange = viewModel::updatePrompt,
                                onModeChange = viewModel::updateMotionMode,
                                onDurationChange = viewModel::updateDuration,
                                onRatioChange = viewModel::updateAspectRatio,
                                onQualityChange = viewModel::updateQuality,
                                onStyleChange = viewModel::updateStyle,
                                onIntensityChange = viewModel::updateIntensity,
                                onApplyPreset = viewModel::applyPreset,
                                onEnhancePrompt = viewModel::enhancePromptWithAi,
                                onGenerateClick = viewModel::startGeneration,
                                onCancelGeneration = viewModel::cancelGeneration,
                                onCreditsClick = { navigateTab(Routes.CREDITS) }
                            )
                        }

                        composable(Routes.GALLERY) {
                            GalleryScreen(
                                videos = userVideos,
                                onVideoClick = { id -> navController.navigate(Routes.resultRoute(id)) },
                                onToggleSave = viewModel::toggleSaveVideo,
                                onCreateClick = { navigateTab(Routes.CREATE) }
                            )
                        }

                        composable(Routes.CREDITS) {
                            CreditsScreen(
                                user = currentUser,
                                transactions = userTransactions,
                                canClaimDaily = currentUser?.let { viewModel.canClaimDaily(it) } ?: false,
                                onClaimDaily = viewModel::claimDailyCredits,
                                onSelectPlan = viewModel::selectSubscriptionPlan
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                user = currentUser,
                                integrations = integrations,
                                onOpenAuth = { navController.navigate(Routes.AUTH) },
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                onUpdateName = viewModel::updateDisplayName,
                                onUpdateIntegration = viewModel::updateApiEndpoint,
                                onSignOut = viewModel::signOut
                            )
                        }

                        composable(Routes.AUTH) {
                            AuthScreen(
                                onSignIn = viewModel::signIn,
                                onSignUp = viewModel::signUp,
                                onResetPassword = viewModel::resetPassword,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminDashboardScreen(
                                stats = appStats,
                                users = allUsers,
                                videos = allVideos,
                                onBack = { navController.popBackStack() },
                                onAdjustCredits = viewModel::adminAdjustCredits,
                                onToggleUserActive = viewModel::adminToggleActive,
                                onToggleUserRole = viewModel::adminToggleRole,
                                onDeleteVideo = { id -> viewModel.deleteVideo(id) },
                                onOpenVideo = { id -> navController.navigate(Routes.resultRoute(id)) }
                            )
                        }

                        composable(
                            route = Routes.RESULT,
                            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
                        ) { entry ->
                            val videoId = entry.arguments?.getString("videoId").orEmpty()
                            val video by viewModel.observeVideoById(videoId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            VideoResultScreen(
                                video = video,
                                aiStatusNotice = viewModel.aiStatusNotice,
                                onBack = { navController.popBackStack() },
                                onDownloadSnapshot = { v -> viewModel.exportSnapshotToGallery(context, v) },
                                onShare = { v -> viewModel.shareVideoPreview(context, v) },
                                onRegenerate = { v ->
                                    viewModel.loadForRegeneration(v)
                                    navigateTab(Routes.CREATE)
                                },
                                onToggleSave = viewModel::toggleSaveVideo,
                                onDelete = { id ->
                                    viewModel.deleteVideo(id) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

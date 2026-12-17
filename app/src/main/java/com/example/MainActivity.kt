package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.AtlasScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.ElProfeTcTheme

object AppRoutes {
    const val ROUTE_ATLAS = "atlas"
    const val ROUTE_STUDIO = "studio"
    const val ROUTE_QUIZ = "quiz"
    const val ROUTE_GUIDE = "guide"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        route = AppRoutes.ROUTE_ATLAS,
        label = "Atlas TC",
        selectedIcon = Icons.Filled.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        testTag = "nav_atlas"
    ),
    NavDestinationItem(
        route = AppRoutes.ROUTE_STUDIO,
        label = "Láminas PDF",
        selectedIcon = Icons.Filled.PictureAsPdf,
        unselectedIcon = Icons.Outlined.PictureAsPdf,
        testTag = "nav_studio"
    ),
    NavDestinationItem(
        route = AppRoutes.ROUTE_QUIZ,
        label = "Quiz",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_quiz"
    ),
    NavDestinationItem(
        route = AppRoutes.ROUTE_GUIDE,
        label = "Guía UH",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_guide"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            var isDarkPacsTheme by rememberSaveable { mutableStateOf(true) }
            ElProfeTcTheme(darkTheme = isDarkPacsTheme) {
                ElProfeTcApp(
                    isDarkTheme = isDarkPacsTheme,
                    onToggleTheme = { isDarkPacsTheme = !isDarkPacsTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElProfeTcApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.ROUTE_ATLAS

    val atlasState by viewModel.atlasState.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val bookmarkedPins by viewModel.bookmarkedPins.collectAsStateWithLifecycle()
    val bestQuizStreak by viewModel.bestQuizStreak.collectAsStateWithLifecycle()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "TC",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "El Profe TC Pro",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Filled.Brightness7 else Icons.Filled.Brightness4,
                                contentDescription = if (isDarkTheme) "Cambiar a modo claro" else "Cambiar a modo PACS oscuro"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.ROUTE_ATLAS,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1040.dp)
                    ) {
                        composable(AppRoutes.ROUTE_ATLAS) {
                            AtlasScreen(
                                state = atlasState,
                                bookmarkedPinIds = bookmarkedPins,
                                onSelectStudy = viewModel::selectStudy,
                                onSelectPlane = viewModel::selectPlane,
                                onToggleTripleMpr = viewModel::toggleTripleMpr,
                                onSelectPin = viewModel::selectPin,
                                onSelectPinFromPlane = viewModel::selectPinFromAnyPlane,
                                onApplyWindowPreset = viewModel::applyWindowPreset,
                                onUpdateManualWindow = viewModel::updateManualWindow,
                                onTogglePins = viewModel::toggleShowPins,
                                onToggleCompass = viewModel::toggleShowCompass,
                                onToggleBookmarksOnly = viewModel::toggleShowBookmarksOnly,
                                onToggleBookmarkPin = viewModel::toggleBookmarkPin,
                                onCreateSheetClick = { singlePlaneOnly ->
                                    viewModel.sendActiveStudyToStudio(singlePlaneOnly)
                                    navigateToTab(AppRoutes.ROUTE_STUDIO)
                                }
                            )
                        }

                        composable(AppRoutes.ROUTE_STUDIO) {
                            StudioScreen(
                                state = studioState,
                                onSelectStudy = viewModel::selectStudioStudy,
                                onImportCustomImage = viewModel::importCustomCtImage,
                                onSetCustomPlane = viewModel::setCustomPlane,
                                onTapCustomCoordinate = viewModel::setPendingCustomPinCoord,
                                onCancelPendingPin = viewModel::clearPendingCustomPinCoord,
                                onConfirmCustomPin = viewModel::addCustomPin,
                                onRemoveLastCustomPin = viewModel::removeLastCustomPin,
                                onUpdateConfig = viewModel::updateSheetConfig,
                                onExportPdf = viewModel::exportPdf,
                                onExportPng = viewModel::exportPngSlide,
                                onDeleteRecord = viewModel::deleteExportedSheet
                            )
                        }

                        composable(AppRoutes.ROUTE_QUIZ) {
                            QuizScreen(
                                state = quizState,
                                bestStreak = bestQuizStreak,
                                onSelectRegionFilter = { filterId -> viewModel.startQuiz(filterId) },
                                onSelectOption = viewModel::submitQuizOption,
                                onNextQuestion = viewModel::nextQuizQuestion,
                                onRestartQuiz = { viewModel.startQuiz() }
                            )
                        }

                        composable(AppRoutes.ROUTE_GUIDE) {
                            GuideScreen()
                        }
                    }
                }
            }
        }
    }
}

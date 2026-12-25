package com.rajmani7584.payloaddumper.ui.screens

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rajmani7584.payloaddumper.LocalSettings
import com.rajmani7584.payloaddumper.MainActivity
import com.rajmani7584.payloaddumper.R
import com.rajmani7584.payloaddumper.model.DataModel
import com.rajmani7584.payloaddumper.model.SettingParam
import com.rajmani7584.payloaddumper.ui.components.LocalColors
import kotlinx.coroutines.launch


@Composable
fun App() {
    val appNavController = rememberNavController()
    val homeNavController = rememberNavController()

    NavHost(appNavController, Screens.App.route) {
        composable(Screens.App.route, enterTransition = {
            fadeIn() + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End)
        }, exitTransition = {
            fadeOut() + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start)
        }) {
            AppLayout(appNavController, homeNavController)
        }
        composable(Screens.Selector.route, arguments = listOf(navArgument("directory") {
            type =
                NavType.BoolType
        })) {
            Selector(appNavController)
        }
    }
}

@Composable
fun AppLayout(
    appNavController: NavHostController,
    homeNavController: NavHostController
) {

    val dataViewModel: DataModel = viewModel(LocalActivity.current as MainActivity)
    val settings by LocalSettings.current.settings.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(0) { 4 }

    val navItems = listOf(stringResource(R.string.nav_bar_home), stringResource(R.string.nav_bar_logs), stringResource(R.string.nav_bar_analyze), stringResource(R.string.nav_bar_settings))

    LaunchedEffect(
        settings.concurrency,
        settings.autoDelete,
        settings.verifyHash,
        settings.bufferSize,
        settings.namingPattern
    ) {
        dataViewModel.setSettingParam(
            SettingParam(
                settings.concurrency, settings.verifyHash, settings.autoDelete, settings.overwrite, settings.bufferSize, settings.namingPattern
            )
        )
    }
    LaunchedEffect(settings.namingPattern) {
        dataViewModel.setupOutputDirectory()
    }

    NavigationSuiteScaffold(
//        navigationSuiteColors = NavigationSuiteDefaults.colors(navigationBarContainerColor = AppTheme.colors.surface),
        navigationItems = {
            navItems.forEachIndexed { index, name ->
                val icon = when (index) {
                    0 -> Icons.Default.Home
                    1 -> Icons.Default.Terminal
                    2 -> Icons.Default.FindInPage
                    3 -> Icons.Default.Settings
                    else -> Icons.Default.Home
                }
                val color = if (pagerState.currentPage == index) LocalColors.current.error else LocalColors.current.onSurface
                NavigationSuiteItem(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch {
                            if (pagerState.currentPage == index && index == 0) {
                                homeNavController.popBackStack(Screens.Home.route, false)
                            } else {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    },
                    icon = { Icon(icon, contentDescription = name, tint = color) },
                    label = { Text(name, color = color) })
            }
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            HorizontalPager(pagerState) { page ->
                when (page) {
                    0 -> HomeScreen(appNavController, homeNavController)
                    1 -> LogScreen()
                    2 -> AnalyzeScreen()
                    3 -> SettingScreen()
                }
            }
        }
    }
}
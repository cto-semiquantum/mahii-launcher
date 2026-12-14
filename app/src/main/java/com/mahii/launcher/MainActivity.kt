package com.mahii.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.mahii.launcher.ui.LauncherViewModel
import com.mahii.launcher.ui.screens.AppDrawerScreen
import com.mahii.launcher.ui.screens.HomeScreen
import com.mahii.launcher.ui.screens.QuickSettingsPanel
import com.mahii.launcher.ui.theme.MahiiLauncherTheme
import com.mahii.launcher.util.DefaultLauncherHelper

private enum class LauncherScreen { HOME, DRAWER, QUICK_SETTINGS }

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val defaultLauncherResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultLauncherStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MahiiLauncherTheme {
                val isDrawerOpen by viewModel.isDrawerOpen.collectAsState()
                val isQuickSettingsOpen by viewModel.isQuickSettingsOpen.collectAsState()
                val filteredApps by viewModel.filteredApps.collectAsState()
                val quickShortcuts by viewModel.quickShortcuts.collectAsState()
                val dockApps by viewModel.dockApps.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                val selectedCategory by viewModel.selectedCategory.collectAsState()
                val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsState()
                val currentTimeMillis by viewModel.currentTimeMillis.collectAsState()
                val batteryStatus by viewModel.batteryStatus.collectAsState()

                BackHandler(enabled = true) {
                    when {
                        isDrawerOpen -> viewModel.closeDrawer()
                        isQuickSettingsOpen -> viewModel.closeQuickSettings()
                    }
                }

                val currentScreen = when {
                    isDrawerOpen -> LauncherScreen.DRAWER
                    isQuickSettingsOpen -> LauncherScreen.QUICK_SETTINGS
                    else -> LauncherScreen.HOME
                }

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "LauncherNavigation"
                ) { screen ->
                    when (screen) {
                        LauncherScreen.DRAWER -> AppDrawerScreen(
                            apps = filteredApps,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onCategorySelected = viewModel::onCategorySelected,
                            onLaunchApp = { app ->
                                viewModel.launchApp(app)
                                viewModel.closeDrawer()
                            },
                            onClose = viewModel::closeDrawer
                        )
                        LauncherScreen.QUICK_SETTINGS -> QuickSettingsPanel(
                            currentTimeMillis = currentTimeMillis,
                            batteryStatus = batteryStatus,
                            onClose = viewModel::closeQuickSettings
                        )
                        LauncherScreen.HOME -> HomeScreen(
                            currentTimeMillis = currentTimeMillis,
                            batteryStatus = batteryStatus,
                            quickShortcuts = quickShortcuts,
                            dockApps = dockApps,
                            isDefaultLauncher = isDefaultLauncher,
                            onSetDefaultLauncher = {
                                val intent = DefaultLauncherHelper.createSetDefaultLauncherIntent(this@MainActivity)
                                defaultLauncherResult.launch(intent)
                            },
                            onOpenDrawer = viewModel::openDrawer,
                            onOpenQuickSettings = viewModel::openQuickSettings,
                            onLaunchApp = viewModel::launchApp
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshApps()
        viewModel.refreshDefaultLauncherStatus()
    }
}

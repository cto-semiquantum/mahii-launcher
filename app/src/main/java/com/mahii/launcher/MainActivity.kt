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
import com.mahii.launcher.ui.theme.MahiiLauncherTheme
import com.mahii.launcher.util.DefaultLauncherHelper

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
                val filteredApps by viewModel.filteredApps.collectAsState()
                val quickShortcuts by viewModel.quickShortcuts.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsState()

                BackHandler(enabled = true) {
                    if (isDrawerOpen) {
                        viewModel.closeDrawer()
                    }
                }

                AnimatedContent(
                    targetState = isDrawerOpen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "LauncherNavigation"
                ) { drawerOpen ->
                    if (drawerOpen) {
                        AppDrawerScreen(
                            apps = filteredApps,
                            searchQuery = searchQuery,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onLaunchApp = { app ->
                                viewModel.launchApp(app)
                                viewModel.closeDrawer()
                            },
                            onClose = viewModel::closeDrawer
                        )
                    } else {
                        HomeScreen(
                            quickShortcuts = quickShortcuts,
                            isDefaultLauncher = isDefaultLauncher,
                            onSetDefaultLauncher = {
                                val intent = DefaultLauncherHelper.createSetDefaultLauncherIntent(this@MainActivity)
                                defaultLauncherResult.launch(intent)
                            },
                            onOpenDrawer = viewModel::openDrawer,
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

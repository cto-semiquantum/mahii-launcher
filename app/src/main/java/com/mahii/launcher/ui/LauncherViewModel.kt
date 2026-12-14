package com.mahii.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahii.launcher.data.AppRepository
import com.mahii.launcher.model.AppInfo
import com.mahii.launcher.util.BatteryStatus
import com.mahii.launcher.util.DefaultLauncherHelper
import com.mahii.launcher.util.SystemStatusMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppCategory(val label: String) {
    ALL("All"),
    PRODUCTIVITY("Productivity"),
    MEDIA("Media"),
    GAMES("Games"),
    UTILITIES("Utilities")
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application.applicationContext)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(AppCategory.ALL)
    val selectedCategory: StateFlow<AppCategory> = _selectedCategory.asStateFlow()

    private val _isDefaultLauncher = MutableStateFlow(
        DefaultLauncherHelper.isDefaultLauncher(application.applicationContext)
    )
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    private val _isDrawerOpen = MutableStateFlow(false)
    val isDrawerOpen: StateFlow<Boolean> = _isDrawerOpen.asStateFlow()

    private val _isQuickSettingsOpen = MutableStateFlow(false)
    val isQuickSettingsOpen: StateFlow<Boolean> = _isQuickSettingsOpen.asStateFlow()

    val currentTimeMillis: StateFlow<Long> = SystemStatusMonitor
        .observeTimeTicks(application.applicationContext)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), System.currentTimeMillis())

    val batteryStatus: StateFlow<BatteryStatus> = SystemStatusMonitor
        .observeBattery(application.applicationContext)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BatteryStatus())

    val filteredApps: StateFlow<List<AppInfo>> = combine(
        _allApps,
        _searchQuery,
        _selectedCategory
    ) { apps, query, category ->
        val byCategory = when (category) {
            AppCategory.ALL -> apps
            AppCategory.PRODUCTIVITY -> apps.filter {
                it.packageName.contains("docs") || it.packageName.contains("mail") ||
                    it.packageName.contains("calendar") || it.packageName.contains("notes") ||
                    it.label.contains("Note", true) || it.label.contains("Mail", true) ||
                    it.label.contains("Calendar", true)
            }
            AppCategory.MEDIA -> apps.filter {
                it.packageName.contains("music") || it.packageName.contains("youtube") ||
                    it.packageName.contains("spotify") || it.packageName.contains("camera") ||
                    it.packageName.contains("gallery") || it.packageName.contains("photos")
            }
            AppCategory.GAMES -> apps.filter {
                it.packageName.contains("game") || it.label.contains("Game", true)
            }
            AppCategory.UTILITIES -> apps.filter {
                it.packageName.contains("settings") || it.packageName.contains("clock") ||
                    it.packageName.contains("calc") || it.packageName.contains("files")
            }
        }
        val list = if (byCategory.isEmpty() && category != AppCategory.ALL) apps else byCategory
        if (query.isBlank()) {
            list
        } else {
            val q = query.trim().lowercase()
            list.filter { it.label.lowercase().contains(q) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dockApps: StateFlow<List<AppInfo>> = _allApps
        .combine(_searchQuery) { apps, _ -> apps.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickShortcuts: StateFlow<List<AppInfo>> = _allApps
        .combine(_searchQuery) { apps, _ -> apps.drop(5).take(4) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            _allApps.value = repository.loadLaunchableApps()
        }
    }

    fun refreshDefaultLauncherStatus() {
        _isDefaultLauncher.value = DefaultLauncherHelper.isDefaultLauncher(getApplication())
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: AppCategory) {
        _selectedCategory.value = category
    }

    fun openDrawer() {
        _isQuickSettingsOpen.value = false
        _isDrawerOpen.value = true
    }

    fun closeDrawer() {
        _isDrawerOpen.value = false
        _searchQuery.value = ""
    }

    fun openQuickSettings() {
        _isDrawerOpen.value = false
        _isQuickSettingsOpen.value = true
    }

    fun closeQuickSettings() {
        _isQuickSettingsOpen.value = false
    }

    fun launchApp(app: AppInfo) {
        repository.launchApp(app)
    }
}

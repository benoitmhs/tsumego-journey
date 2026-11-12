package com.mrsanglier.tsumegohero.coreui.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class DashboardTab {
    Play,
    Collections,
}

/** Lets a screen outside the dashboard ask it to show a tab when coming back to it. */
class DashboardTabManager {
    private val _requestedTab = MutableStateFlow<DashboardTab?>(null)
    val requestedTab: StateFlow<DashboardTab?> = _requestedTab.asStateFlow()

    fun request(tab: DashboardTab) {
        _requestedTab.value = tab
    }

    fun consume() {
        _requestedTab.value = null
    }
}

package com.mrsanglier.tsumegohero.dashboard.navigation

import androidx.lifecycle.ViewModel
import com.mrsanglier.tsumegohero.coreui.componants.loading.LoadingManager
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.navigation.DashboardTab
import com.mrsanglier.tsumegohero.coreui.navigation.DashboardTabManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardViewModel(
    private val loadingManager: LoadingManager,
    private val dashboardTabManager: DashboardTabManager,
) : ViewModel() {
    /** Tab asked by a screen outside the dashboard */
    val requestedTab: StateFlow<DashboardTab?> = dashboardTabManager.requestedTab

    fun consumeRequestedTab() {
        dashboardTabManager.consume()
    }

    private val _bottomSheet = MutableStateFlow<THModalBottomSheetState?>(null)
    val bottomSheet: StateFlow<THModalBottomSheetState?> get() = _bottomSheet.asStateFlow()
}

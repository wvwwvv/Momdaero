package com.example.momdaero.example02.uicomponents.parent
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentUiViewModel : ViewModel() {

    // 경로 생성 버튼 활성화
    private val _isAddingRoute = MutableStateFlow(false)
    val isAddingRoute: StateFlow<Boolean> = _isAddingRoute

    // 경로 전송 버튼 활성화
    private val _confirmRoute = MutableStateFlow(false)
    val confirmRoute: StateFlow<Boolean> = _confirmRoute

    // 경로 취소 버튼 활성화
    private val _routeInProgress = MutableStateFlow(false)
    val routeInProgress: StateFlow<Boolean> = _routeInProgress

    fun setIsAddingRoute(value: Boolean) {
        _isAddingRoute.value = value
    }

    fun setConfirmRoute(value: Boolean) {
        _confirmRoute.value = value
    }

    fun setRouteInProgress(value: Boolean) {
        _routeInProgress.value = value
    }
}

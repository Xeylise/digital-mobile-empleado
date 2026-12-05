package com.example.homework1.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homework1.data.EmployeeApiClient
import com.example.homework1.data.KycCaseDetail
import com.example.homework1.data.KycCaseSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import org.json.JSONObject

class EmployeeViewModel(application: Application) : AndroidViewModel(application) {

    private val apiClient = EmployeeApiClient(application.applicationContext)

    private val _operatorName = MutableStateFlow("Paola Castro")
    val operatorName: StateFlow<String> = _operatorName.asStateFlow()

    private val _cases = MutableStateFlow<List<KycCaseSummary>>(emptyList())
    val cases: StateFlow<List<KycCaseSummary>> = _cases.asStateFlow()

    private val _selectedCase = MutableStateFlow<KycCaseDetail?>(null)
    val selectedCase: StateFlow<KycCaseDetail?> = _selectedCase.asStateFlow()

    private val _dashboardStats = MutableStateFlow<JSONObject?>(null)
    val dashboardStats: StateFlow<JSONObject?> = _dashboardStats.asStateFlow()

    private val _monthlyReport = MutableStateFlow<JSONObject?>(null)
    val monthlyReport: StateFlow<JSONObject?> = _monthlyReport.asStateFlow()

    private val _currentTimezone = MutableStateFlow("America/Bogota")
    val currentTimezone: StateFlow<String> = _currentTimezone.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    suspend fun loginEmployee(email: String, password: String): Pair<Boolean, String> {
        _isLoading.value = true
        return try {
            val res = apiClient.loginEmployee(email, password)
            if (res.success) {
                _operatorName.value = res.fullName.ifBlank { "Operator" }
                loadCasesInternal()
                loadDashboardStatsInternal()
                Pair(true, "")
            } else {
                Pair(false, res.errorMessage)
            }
        } finally {
            _isLoading.value = false
        }
    }

    fun loadCases(status: String = "", search: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                loadCasesInternal(status, search)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            loadDashboardStatsInternal()
        }
    }

    fun loadMonthlyReport(originMonth: String = "", compMonth: String = "", goal: Int = 20) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val (ok, json) = apiClient.getMonthlyReport(originMonth, compMonth, goal)
                if (ok) {
                    _monthlyReport.value = json
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadCaseDetail(caseId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _selectedCase.value = apiClient.getCaseById(caseId)
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun assignSelectedCase(): Boolean {
        val id = _selectedCase.value?.summary?.id ?: return false
        val (ok, _) = apiClient.assignCase(id, _operatorName.value)
        if (ok) {
            _selectedCase.value = apiClient.getCaseById(id)
            loadCasesInternal()
            loadDashboardStatsInternal()
        }
        return ok
    }

    suspend fun submitDecision(
        status: String,
        verificationDecision: String,
        accountStatusDecision: String,
        notes: String
    ): Pair<Boolean, String> {
        val id = _selectedCase.value?.summary?.id ?: return Pair(false, "No hay caso seleccionado")
        val (ok, json) = if (status == "action_required") {
            apiClient.requestAdditionalDoc(id, notes)
        } else {
            apiClient.makeCaseDecision(id, status, verificationDecision, accountStatusDecision, notes)
        }
        if (ok) {
            loadCasesInternal()
            loadDashboardStatsInternal()
            return Pair(true, "")
        }
        return Pair(false, json.optString("message", "Error enviando decisión"))
    }

    fun getDocumentViewUrl(id: Long): String = apiClient.getDocumentViewUrl(id)
    fun getToken(): String? = apiClient.getToken()

    fun fetchCurrentSettings() {
        viewModelScope.launch {
            val (ok, json) = apiClient.getEmployeeSettings()
            if (ok) {
                val settings = json.optJSONObject("settings") ?: json
                val tz = settings.optString("timezone", "")
                if (tz.isNotBlank()) {
                    _currentTimezone.value = tz
                }
            }
        }
    }

    suspend fun updateTimezone(timezone: String): Pair<Boolean, String> {
        val (ok, json) = apiClient.updateEmployeeSettings("es", timezone, true)
        if (ok) {
            _currentTimezone.value = timezone
        }
        return Pair(ok, json.optString("message", if (ok) "Zona horaria actualizada correctamente" else "Error actualizando zona horaria"))
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Pair<Boolean, String> {
        return apiClient.changePassword(currentPassword, newPassword)
    }

    fun logout() {
        viewModelScope.launch {
            apiClient.logout()
        }
        _cases.value = emptyList()
        _selectedCase.value = null
        _dashboardStats.value = null
        _monthlyReport.value = null
    }

    private suspend fun loadCasesInternal(status: String = "", search: String = "") {
        _cases.value = apiClient.getCases(status, search)
    }

    private suspend fun loadDashboardStatsInternal() {
        val (ok, json) = apiClient.getDashboardStats()
        if (ok) {
            _dashboardStats.value = json
        }
    }
}

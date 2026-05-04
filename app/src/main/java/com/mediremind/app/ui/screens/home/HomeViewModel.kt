package com.mediremind.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import com.mediremind.app.domain.usecase.LogDoseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class TodayDoseItem(
    val doseLog: DoseLog,
    val medicine: Medicine
)

data class HomeUiState(
    val todayDoses: List<TodayDoseItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val showBatteryPrompt: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MedicineRepository,
    private val logDoseUseCase: LogDoseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTodayDoses()
    }

    private fun loadTodayDoses() {
        viewModelScope.launch {
            val startOfDay = getStartOfDay()
            val endOfDay = startOfDay + 24 * 60 * 60 * 1000L

            repository.getDoseLogsForDay(startOfDay, endOfDay)
                .combine(repository.getAllActiveMedicines()) { logs, medicines ->
                    val medicineMap = medicines.associateBy { it.id }
                    logs.mapNotNull { log ->
                        medicineMap[log.medicineId]?.let { med ->
                            TodayDoseItem(log, med)
                        }
                    }.sortedBy { it.doseLog.scheduledTime }
                }
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
                }
                .collect { items ->
                    _uiState.update { it.copy(todayDoses = items, isLoading = false) }
                }
        }
    }

    fun takeDose(medicineId: Int, scheduledTime: Long) {
        viewModelScope.launch {
            logDoseUseCase.takeDose(medicineId, scheduledTime).onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun skipDose(medicineId: Int, scheduledTime: Long) {
        viewModelScope.launch {
            logDoseUseCase.skipDose(medicineId, scheduledTime).onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissBatteryPrompt() {
        _uiState.update { it.copy(showBatteryPrompt = false) }
    }

    private fun getStartOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}

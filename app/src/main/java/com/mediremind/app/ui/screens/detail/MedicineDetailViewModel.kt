package com.mediremind.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import com.mediremind.app.domain.usecase.DeleteMedicineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class AdherenceDay(
    val label: String,     // "Mon", "Tue", etc.
    val total: Int,
    val taken: Int
)

data class DetailUiState(
    val medicine: Medicine? = null,
    val doseLogs: List<DoseLog> = emptyList(),
    val adherenceData: List<AdherenceDay> = emptyList(),
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class MedicineDetailViewModel @Inject constructor(
    private val repository: MedicineRepository,
    private val deleteMedicineUseCase: DeleteMedicineUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun load(medicineId: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val sevenDaysAgo = now - 7 * 24 * 60 * 60 * 1000L

            repository.getMedicineByIdFlow(medicineId)
                .combine(
                    repository.getDoseLogsForMedicineBetween(medicineId, sevenDaysAgo, now)
                ) { medicine, logs ->
                    val adherence = buildAdherenceData(logs)
                    Triple(medicine, logs, adherence)
                }
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
                }
                .collect { (medicine, logs, adherence) ->
                    _uiState.update {
                        it.copy(
                            medicine = medicine,
                            doseLogs = logs.sortedByDescending { l -> l.scheduledTime },
                            adherenceData = adherence,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun deleteMedicine() {
        val medicine = _uiState.value.medicine ?: return
        viewModelScope.launch {
            deleteMedicineUseCase(medicine).fold(
                onSuccess = { _uiState.update { it.copy(isDeleted = true) } },
                onFailure = { e -> _uiState.update { it.copy(errorMessage = e.message) } }
            )
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    private fun buildAdherenceData(logs: List<DoseLog>): List<AdherenceDay> {
        val days = mutableListOf<AdherenceDay>()
        val cal = Calendar.getInstance()
        val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

        for (i in 6 downTo 0) {
            val dayCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = dayCal.timeInMillis
            val endOfDay = startOfDay + 24 * 60 * 60 * 1000L
            val dayLogs = logs.filter { it.scheduledTime in startOfDay until endOfDay }
            days.add(
                AdherenceDay(
                    label = dayLabels[dayCal.get(Calendar.DAY_OF_WEEK) - 1],
                    total = dayLogs.size,
                    taken = dayLogs.count { it.status == DoseStatus.TAKEN }
                )
            )
        }
        return days
    }
}

package com.mediremind.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class HistoryItem(val doseLog: DoseLog, val medicine: Medicine)
data class HistoryGroup(val dateLabel: String, val items: List<HistoryItem>)

data class HistoryUiState(
    val groups: List<HistoryGroup> = emptyList(),
    val medicines: List<Medicine> = emptyList(),
    val selectedMedicineId: Int? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val selectedMedicineFilter = MutableStateFlow<Int?>(null)

    init {
        val now = System.currentTimeMillis()
        val thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000

        viewModelScope.launch {
            combine(
                repository.getDoseLogsBetween(thirtyDaysAgo, now),
                repository.getAllMedicines(),
                selectedMedicineFilter
            ) { logs, medicines, filterId ->
                val medicineMap = medicines.associateBy { it.id }
                val filtered = if (filterId != null) logs.filter { it.medicineId == filterId } else logs
                val items = filtered.mapNotNull { log ->
                    medicineMap[log.medicineId]?.let { HistoryItem(log, it) }
                }.sortedByDescending { it.doseLog.scheduledTime }

                val groups = items.groupBy { item ->
                    SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault())
                        .format(Date(item.doseLog.scheduledTime))
                }.map { (date, groupItems) -> HistoryGroup(date, groupItems) }

                Triple(groups, medicines, filterId)
            }
            .catch { e -> _uiState.update { it.copy(errorMessage = e.message, isLoading = false) } }
            .collect { (groups, medicines, filterId) ->
                _uiState.update {
                    it.copy(
                        groups = groups,
                        medicines = medicines,
                        selectedMedicineId = filterId,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun filterByMedicine(medicineId: Int?) {
        selectedMedicineFilter.value = medicineId
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}

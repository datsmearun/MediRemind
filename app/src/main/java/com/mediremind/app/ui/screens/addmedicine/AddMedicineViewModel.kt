package com.mediremind.app.ui.screens.addmedicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import com.mediremind.app.domain.usecase.AddMedicineUseCase
import com.mediremind.app.domain.usecase.UpdateMedicineUseCase
import com.mediremind.app.ui.theme.CardColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class AddMedicineUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,

    // Form fields
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "Once daily",
    val mealTiming: String = "After meal",
    val reminderTimes: List<String> = listOf("08:00"),
    val stockCount: String = "30",
    val refillAlertAt: String = "5",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,
    val color: String = CardColors.first(),
    val isActive: Boolean = true
)

@HiltViewModel
class AddMedicineViewModel @Inject constructor(
    private val repository: MedicineRepository,
    private val addMedicineUseCase: AddMedicineUseCase,
    private val updateMedicineUseCase: UpdateMedicineUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMedicineUiState())
    val uiState: StateFlow<AddMedicineUiState> = _uiState.asStateFlow()

    private var editingMedicineId: Int? = null

    fun loadMedicineForEdit(medicineId: Int) {
        viewModelScope.launch {
            val medicine = repository.getMedicineById(medicineId) ?: return@launch
            editingMedicineId = medicineId
            _uiState.update { state ->
                state.copy(
                    name = medicine.name,
                    dosage = medicine.dosage,
                    frequency = medicine.frequency,
                    mealTiming = medicine.mealTiming,
                    reminderTimes = medicine.reminderTimes.split(",").map { it.trim() },
                    stockCount = medicine.stockCount.toString(),
                    refillAlertAt = medicine.refillAlertAt.toString(),
                    startDate = medicine.startDate,
                    endDate = medicine.endDate,
                    color = medicine.color,
                    isActive = medicine.isActive
                )
            }
        }
    }

    fun updateName(name: String) = _uiState.update { it.copy(name = name) }
    fun updateDosage(dosage: String) = _uiState.update { it.copy(dosage = dosage) }
    fun updateFrequency(frequency: String) {
        val defaultTimes = when (frequency) {
            "Once daily" -> listOf("08:00")
            "Twice daily" -> listOf("08:00", "20:00")
            "Three times daily" -> listOf("08:00", "14:00", "20:00")
            else -> _uiState.value.reminderTimes
        }
        _uiState.update { it.copy(frequency = frequency, reminderTimes = defaultTimes) }
    }
    fun updateMealTiming(mealTiming: String) = _uiState.update { it.copy(mealTiming = mealTiming) }
    fun updateReminderTime(index: Int, time: String) {
        val times = _uiState.value.reminderTimes.toMutableList()
        if (index < times.size) times[index] = time
        _uiState.update { it.copy(reminderTimes = times) }
    }
    fun addReminderTime() {
        val times = _uiState.value.reminderTimes.toMutableList()
        times.add("12:00")
        _uiState.update { it.copy(reminderTimes = times) }
    }
    fun removeReminderTime(index: Int) {
        val times = _uiState.value.reminderTimes.toMutableList()
        if (times.size > 1) times.removeAt(index)
        _uiState.update { it.copy(reminderTimes = times) }
    }
    fun updateStockCount(count: String) = _uiState.update { it.copy(stockCount = count) }
    fun updateRefillAlertAt(value: String) = _uiState.update { it.copy(refillAlertAt = value) }
    fun updateStartDate(date: Long) = _uiState.update { it.copy(startDate = date) }
    fun updateEndDate(date: Long?) = _uiState.update { it.copy(endDate = date) }
    fun updateColor(color: String) = _uiState.update { it.copy(color = color) }
    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    fun saveMedicine() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Medicine name cannot be empty") }
            return
        }
        if (state.dosage.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Dosage cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val medicine = Medicine(
                id = editingMedicineId ?: 0,
                name = state.name.trim(),
                dosage = state.dosage.trim(),
                frequency = state.frequency,
                mealTiming = state.mealTiming,
                reminderTimes = state.reminderTimes.joinToString(","),
                stockCount = state.stockCount.toIntOrNull() ?: 30,
                refillAlertAt = state.refillAlertAt.toIntOrNull() ?: 5,
                startDate = state.startDate,
                endDate = state.endDate,
                color = state.color,
                isActive = state.isActive
            )

            val result = if (editingMedicineId != null) {
                updateMedicineUseCase(medicine)
            } else {
                addMedicineUseCase(medicine).map { Unit }
            }

            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, isSaved = true) } },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
            )
        }
    }
}

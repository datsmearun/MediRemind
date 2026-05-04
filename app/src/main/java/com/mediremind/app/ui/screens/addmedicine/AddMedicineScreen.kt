package com.mediremind.app.ui.screens.addmedicine

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediremind.app.ui.theme.CardColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    medicineId: Int?,
    onNavigateBack: () -> Unit,
    viewModel: AddMedicineViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = medicineId != null

    LaunchedEffect(medicineId) {
        if (medicineId != null) viewModel.loadMedicineForEdit(medicineId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onNavigateBack()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val frequencies = listOf("Once daily", "Twice daily", "Three times daily", "Custom")
    val mealTimings = listOf("Before meal", "After meal", "With meal", "Empty stomach")

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Medicine" else "Add Medicine") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Medicine Name ───────────────────────────────────────────────────
            SectionLabel("Medicine Name")
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                label = { Text("e.g. Metformin") },
                leadingIcon = { Icon(Icons.Default.Medication, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // ── Dosage ──────────────────────────────────────────────────────────
            SectionLabel("Dosage")
            OutlinedTextField(
                value = uiState.dosage,
                onValueChange = viewModel::updateDosage,
                label = { Text("e.g. 500mg") },
                leadingIcon = { Icon(Icons.Default.Science, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // ── Frequency ───────────────────────────────────────────────────────
            SectionLabel("Frequency")
            SingleChoiceChips(
                options = frequencies,
                selected = uiState.frequency,
                onSelect = viewModel::updateFrequency
            )

            // ── Meal Timing ─────────────────────────────────────────────────────
            SectionLabel("Meal Timing")
            SingleChoiceChips(
                options = mealTimings,
                selected = uiState.mealTiming,
                onSelect = viewModel::updateMealTiming
            )

            // ── Reminder Times ──────────────────────────────────────────────────
            SectionLabel("Reminder Times")
            uiState.reminderTimes.forEachIndexed { index, time ->
                ReminderTimeRow(
                    time = time,
                    onTimeChange = { viewModel.updateReminderTime(index, it) },
                    onRemove = if (uiState.reminderTimes.size > 1) {
                        { viewModel.removeReminderTime(index) }
                    } else null,
                    context = context
                )
            }
            if (uiState.frequency == "Custom") {
                TextButton(
                    onClick = viewModel::addReminderTime,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add Time")
                }
            }

            // ── Stock & Refill ──────────────────────────────────────────────────
            SectionLabel("Stock Management")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.stockCount,
                    onValueChange = viewModel::updateStockCount,
                    label = { Text("Pills left") },
                    leadingIcon = { Icon(Icons.Default.Inventory, null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = uiState.refillAlertAt,
                    onValueChange = viewModel::updateRefillAlertAt,
                    label = { Text("Alert at") },
                    leadingIcon = { Icon(Icons.Default.NotificationsActive, null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            // ── Dates ───────────────────────────────────────────────────────────
            SectionLabel("Schedule")
            DatePickerField(
                label = "Start Date",
                dateMillis = uiState.startDate,
                onDateSelected = { it?.let { date -> viewModel.updateStartDate(date) } },
                context = context
            )
            DatePickerField(
                label = "End Date (optional)",
                dateMillis = uiState.endDate,
                onDateSelected = viewModel::updateEndDate,
                context = context,
                allowClear = true
            )

            // ── Color Picker ────────────────────────────────────────────────────
            SectionLabel("Card Color")
            ColorPickerRow(
                selectedColor = uiState.color,
                onColorSelected = viewModel::updateColor
            )

            Spacer(Modifier.height(8.dp))

            // ── Save Button ─────────────────────────────────────────────────────
            Button(
                onClick = viewModel::saveMedicine,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEditing) "Update Medicine" else "Save Medicine",
                        style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleChoiceChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option, style = MaterialTheme.typography.labelLarge) }
            )
        }
    }
}

@Composable
fun ReminderTimeRow(
    time: String,
    onTimeChange: (String) -> Unit,
    onRemove: (() -> Unit)?,
    context: android.content.Context
) {
    var showPicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = time,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.weight(1f).clickable { showPicker = true },
            label = { Text("Time") },
            leadingIcon = { Icon(Icons.Default.AccessTime, null) },
            shape = RoundedCornerShape(12.dp),
            enabled = false,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        IconButton(onClick = { showPicker = true }) {
            Icon(Icons.Default.Edit, contentDescription = "Edit Time",
                tint = MaterialTheme.colorScheme.primary)
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showPicker) {
        val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onTimeChange(String.format("%02d:%02d", hour, minute))
                showPicker = false
            },
            parts.getOrNull(0) ?: 8,
            parts.getOrNull(1) ?: 0,
            false
        ).also { it.setOnCancelListener { showPicker = false } }.show()
    }
}

@Composable
fun DatePickerField(
    label: String,
    dateMillis: Long?,
    onDateSelected: (Long?) -> Unit,
    context: android.content.Context,
    allowClear: Boolean = false
) {
    var showPicker by remember { mutableStateOf(false) }
    val displayText = dateMillis?.let {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
    } ?: "Not set"

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.weight(1f).clickable { showPicker = true },
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.DateRange, null) },
            shape = RoundedCornerShape(12.dp),
            enabled = false,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        IconButton(onClick = { showPicker = true }) {
            Icon(Icons.Default.Edit, contentDescription = "Pick date",
                tint = MaterialTheme.colorScheme.primary)
        }
        if (allowClear && dateMillis != null) {
            IconButton(onClick = { onDateSelected(null) }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showPicker) {
        val cal = Calendar.getInstance().apply {
            if (dateMillis != null) timeInMillis = dateMillis
        }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val selected = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                onDateSelected(selected)
                showPicker = false
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).also { it.setOnCancelListener { showPicker = false } }.show()
    }
}

@Composable
fun ColorPickerRow(selectedColor: String, onColorSelected: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(CardColors) { hex ->
            val color = try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (e: Exception) { Color.Gray }
            val isSelected = hex == selectedColor
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isSelected) Modifier.border(3.dp, Color.White, CircleShape)
                        else Modifier
                    )
                    .clickable { onColorSelected(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

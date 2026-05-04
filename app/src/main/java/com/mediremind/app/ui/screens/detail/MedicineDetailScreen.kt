package com.mediremind.app.ui.screens.detail

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.ui.theme.MissedRed
import com.mediremind.app.ui.theme.SkippedOrange
import com.mediremind.app.ui.theme.TakenGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDetailScreen(
    medicineId: Int,
    onNavigateBack: () -> Unit,
    onEditMedicine: (Int) -> Unit,
    viewModel: MedicineDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(medicineId) { viewModel.load(medicineId) }
    LaunchedEffect(uiState.isDeleted) { if (uiState.isDeleted) onNavigateBack() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Medicine?") },
            text = { Text("This will delete all dose logs and cancel all reminders for ${uiState.medicine?.name}. This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteMedicine(); showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(uiState.medicine?.name ?: "Medicine Detail") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { uiState.medicine?.let { onEditMedicine(it.id) } }) {
                        Icon(Icons.Default.Edit, "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val medicine = uiState.medicine ?: return@Scaffold
        val cardColor = try { Color(android.graphics.Color.parseColor(medicine.color)) }
        catch (e: Exception) { Color(0xFF1D9E75) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Medicine Info Card
            item { MedicineInfoCard(medicine, cardColor) }

            // Adherence Chart
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("7-Day Adherence", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(16.dp))
                        AdherenceBarChart(data = uiState.adherenceData, barColor = cardColor)
                    }
                }
            }

            // Dose History header
            item {
                Text("Dose History", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            if (uiState.doseLogs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No dose history yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(uiState.doseLogs) { log ->
                    DoseHistoryRow(doseLog = log)
                }
            }
        }
    }
}

@Composable
fun MedicineInfoCard(medicine: Medicine, cardColor: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(cardColor,
                RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)))
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(medicine.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                        Text(medicine.dosage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (medicine.isActive) TakenGreen.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            if (medicine.isActive) "Active" else "Inactive",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = if (medicine.isActive) TakenGreen else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Divider()
                Spacer(Modifier.height(12.dp))
                InfoRow(Icons.Default.Repeat, "Frequency", medicine.frequency)
                InfoRow(Icons.Default.Restaurant, "Meal Timing", medicine.mealTiming)
                InfoRow(Icons.Default.AccessTime, "Reminder Times",
                    medicine.reminderTimes.replace(",", ", "))
                InfoRow(Icons.Default.Inventory2, "Stock",
                    "${medicine.stockCount} pills remaining (alert at ${medicine.refillAlertAt})")
                if (medicine.stockCount <= medicine.refillAlertAt) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null,
                                tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Low stock — time to refill!",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, null, modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text("$label: ", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
        Text(value, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AdherenceBarChart(data: List<AdherenceDay>, barColor: Color) {
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        animProgress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }
    val progress by animProgress.asState()

    if (data.isEmpty()) {
        Text("No data available", color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        return
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val emptyBarColor = MaterialTheme.colorScheme.outlineVariant

    Row(
        modifier = Modifier.fillMaxWidth().height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { day ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                val fillRatio = if (day.total > 0) (day.taken.toFloat() / day.total) * progress else 0f
                Canvas(modifier = Modifier.weight(1f).fillMaxWidth(0.65f)) {
                    val barWidth = size.width
                    val totalHeight = size.height
                    // Track
                    drawRoundRect(
                        color = trackColor,
                        size = Size(barWidth, totalHeight),
                        cornerRadius = CornerRadius(barWidth / 2)
                    )
                    // Fill
                    val fillHeight = totalHeight * fillRatio
                    if (fillHeight > 0) {
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(0f, totalHeight - fillHeight),
                            size = Size(barWidth, fillHeight),
                            cornerRadius = CornerRadius(barWidth / 2)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(day.label, style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                Text("${day.taken}/${day.total}",
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun DoseHistoryRow(doseLog: DoseLog) {
    val timeStr = remember(doseLog.scheduledTime) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(doseLog.scheduledTime))
    }
    val (statusColor, statusText) = when (doseLog.status) {
        DoseStatus.TAKEN -> TakenGreen to "✅ Taken"
        DoseStatus.MISSED -> MissedRed to "❌ Missed"
        DoseStatus.SKIPPED -> SkippedOrange to "⏭ Skipped"
        else -> Color.Gray to "⏳ Pending"
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = statusColor.copy(alpha = 0.07f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(timeStr, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                if (doseLog.takenTime != null) {
                    val takenStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(doseLog.takenTime))
                    Text("Taken at $takenStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(statusText,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor)
        }
    }
}

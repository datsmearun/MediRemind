package com.mediremind.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.mediremind.app.domain.usecase.RescheduleAllAlarmsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RescheduleAlarmsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val rescheduleAllAlarmsUseCase: RescheduleAllAlarmsUseCase
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            rescheduleAllAlarmsUseCase()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

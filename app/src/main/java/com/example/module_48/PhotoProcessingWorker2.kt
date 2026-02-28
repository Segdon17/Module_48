package com.example.module_48

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlin.random.Random

class PhotoProcessingWorker2(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Obtener datos del worker anterior
            val compressedPath = inputData.getString("compressed_path") ?: "unknown"
            Log.d("WorkManager", "Worker 2: Procesando $compressedPath")

            // Simular progreso
            for (i in 1..10) {
                if (!currentCoroutineContext().isActive) {
                    return Result.failure()
                }

                setProgress(Data.Builder().putInt("progress", i * 10).build())
                delay(250)
            }

            // Simular éxito (90% de probabilidad)
            if (Random.nextInt(100) < 90) {
                Log.d("WorkManager", "Worker 2: Marca de agua agregada")
                Result.success(
                    Data.Builder()
                        .putString("watermarked_path", "/storage/photo_watermarked.jpg")
                        .putString("watermark_text", "© Module_48")
                        .build()
                )
            } else {
                Log.e("WorkManager", "Worker 2: Error al agregar marca de agua")
                Result.failure(
                    Data.Builder()
                        .putString("error", "Error al agregar marca de agua")
                        .build()
                )
            }
        } catch (e: Exception) {
            Log.e("WorkManager", "Worker 2: Excepción", e)
            Result.failure(
                Data.Builder()
                    .putString("error", e.message ?: "Error desconocido")
                    .build()
            )
        }
    }
}
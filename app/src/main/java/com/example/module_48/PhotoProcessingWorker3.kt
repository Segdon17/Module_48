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

class PhotoProcessingWorker3(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Obtener datos del worker anterior
            val watermarkedPath = inputData.getString("watermarked_path") ?: "unknown"
            Log.d("WorkManager", "Worker 3: Subiendo $watermarkedPath")

            // Simular progreso de subida
            for (i in 1..10) {
                if (!currentCoroutineContext().isActive) {
                    return Result.failure()
                }

                setProgress(Data.Builder().putInt("progress", i * 10).build())
                delay(400)
            }

            // Simular éxito (90% de probabilidad)
            if (Random.nextInt(100) < 90) {
                Log.d("WorkManager", "Worker 3: Subida exitosa")
                Result.success(
                    Data.Builder()
                        .putString("cloud_url", "https://cloud.example.com/photos/photo_final.jpg")
                        .putString("file_name", "photo_final.jpg")
                        .build()
                )
            } else {
                Log.e("WorkManager", "Worker 3: Error en subida")
                Result.failure(
                    Data.Builder()
                        .putString("error", "Error al subir a la nube")
                        .build()
                )
            }
        } catch (e: Exception) {
            Log.e("WorkManager", "Worker 3: Excepción", e)
            Result.failure(
                Data.Builder()
                    .putString("error", e.message ?: "Error desconocido")
                    .build()
            )
        }
    }
}
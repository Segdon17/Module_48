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

class PhotoProcessingWorker1(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            Log.d("WorkManager", "Worker 1: Iniciando compresión")

            // Simular progreso
            for (i in 1..10) {
                if (!currentCoroutineContext().isActive) {
                    return Result.failure()
                }

                setProgress(Data.Builder().putInt("progress", i * 10).build())
                delay(300)
            }

            // Simular compresión exitosa (90% de probabilidad)
            if (Random.nextInt(100) < 90) {
                Log.d("WorkManager", "Worker 1: Compresión exitosa")
                Result.success(
                    Data.Builder()
                        .putString("compressed_path", "/storage/photo_compressed.jpg")
                        .putInt("original_size", 5242880)
                        .putInt("compressed_size", 1048576)
                        .build()
                )
            } else {
                Log.e("WorkManager", "Worker 1: Error en compresión")
                Result.failure(
                    Data.Builder()
                        .putString("error", "Error al comprimir la imagen")
                        .build()
                )
            }
        } catch (e: Exception) {
            Log.e("WorkManager", "Worker 1: Excepción", e)
            Result.failure(
                Data.Builder()
                    .putString("error", e.message ?: "Error desconocido")
                    .build()
            )
        }
    }
}
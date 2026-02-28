package com.example.module_48

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.*
import com.example.module_48.ui.theme.Module_48Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Module_48Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PhotoProcessingScreen()
                }
            }
        }
    }
}

@Composable
fun PhotoProcessingScreen() {

    val context = LocalContext.current
    val workManager = WorkManager.getInstance(context)

    var isProcessing by remember { mutableStateOf(false) }
    var currentStep by remember { mutableStateOf("") }
    var progress by remember { mutableIntStateOf(0) }
    var resultMessage by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val uniqueWorkName = "photo_processing_chain"


    val workInfos by workManager
        .getWorkInfosForUniqueWorkLiveData(uniqueWorkName)
        .observeAsState(initial = emptyList())

    LaunchedEffect(workInfos) {

        val infos = workInfos

        if (infos.isNotEmpty()) {

            val activeWork = infos.firstOrNull { it.state == WorkInfo.State.RUNNING }

            if (activeWork != null) {
                isProcessing = true

                val workTags = activeWork.tags

                when {
                    workTags.any { it.contains("Worker1") } -> {
                        currentStep = "Comprimiendo foto..."
                    }
                    workTags.any { it.contains("Worker2") } -> {
                        currentStep = "Agregando marca de agua..."
                    }
                    workTags.any { it.contains("Worker3") } -> {
                        currentStep = "Subiendo a la nube..."
                    }
                }

                progress = activeWork.progress.getInt("progress", 0)
            }

            val allFinished = infos.all {
                it.state == WorkInfo.State.SUCCEEDED ||
                        it.state == WorkInfo.State.FAILED ||
                        it.state == WorkInfo.State.CANCELLED
            }

            if (allFinished) {

                val succeeded = infos.all { it.state == WorkInfo.State.SUCCEEDED }
                val failed = infos.any { it.state == WorkInfo.State.FAILED }

                if (succeeded && infos.size == 3) {

                    val lastWork = infos.find {
                        it.tags.any { tag -> tag.contains("Worker3") }
                    }

                    val fileName =
                        lastWork?.outputData?.getString("file_name") ?: "photo_final.jpg"

                    val cloudUrl =
                        lastWork?.outputData?.getString("cloud_url") ?: ""

                    resultMessage = "✅ ¡Listo! Foto subida: $fileName"

                    if (cloudUrl.isNotEmpty()) {
                        resultMessage += "\n📎 $cloudUrl"
                    }

                    errorMessage = ""

                } else if (failed) {

                    val failedWork = infos.find {
                        it.state == WorkInfo.State.FAILED
                    }

                    val error =
                        failedWork?.outputData?.getString("error") ?: "Error desconocido"

                    errorMessage = "❌ Error: $error"
                    resultMessage = ""
                }

                isProcessing = false
                progress = 0
                currentStep = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Procesamiento de Foto",
            fontSize = 28.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text(
            text = currentStep.ifEmpty {
                if (resultMessage.isNotEmpty())
                    "Completado"
                else
                    "Esperando inicio..."
            },
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (isProcessing) {


            LinearProgressIndicator(
                progress = progress / 100f,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            Text(
                text = "$progress%",
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

        } else {
            Spacer(modifier = Modifier.height(48.dp))
        }

        Button(
            onClick = {

                val worker1 =
                    OneTimeWorkRequestBuilder<PhotoProcessingWorker1>()
                        .addTag("Worker1")
                        .setInputData(
                            Data.Builder()
                                .putString("photo_path", "/storage/original_photo.jpg")
                                .build()
                        )
                        .build()

                val worker2 =
                    OneTimeWorkRequestBuilder<PhotoProcessingWorker2>()
                        .addTag("Worker2")
                        .build()

                val worker3 =
                    OneTimeWorkRequestBuilder<PhotoProcessingWorker3>()
                        .addTag("Worker3")
                        .build()

                workManager.beginUniqueWork(
                    uniqueWorkName,
                    ExistingWorkPolicy.REPLACE,
                    worker1
                )
                    .then(worker2)
                    .then(worker3)
                    .enqueue()

                resultMessage = ""
                errorMessage = ""
            },
            enabled = !isProcessing,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Text("Iniciar procesamiento", fontSize = 18.sp)
        }

        if (resultMessage.isNotEmpty()) {
            Text(
                text = resultMessage,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 24.dp)
            )
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}
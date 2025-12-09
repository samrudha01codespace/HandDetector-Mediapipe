package com.samrudha.handdetector

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
fun cameraPreview(
    helperFunctions: HelperFunctions
){
    val context = LocalContext.current
    val lensFacing = CameraSelector.LENS_FACING_FRONT
    val lifecycleOwner = LocalLifecycleOwner.current
    val preview = Preview.Builder().build()
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_START
        }
    }

    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .build()
            .also {
                it.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                    helperFunctions.detectHand(imageProxy)
                }
            }
    }
    val cameraxSelector = CameraSelector.Builder().requireLensFacing(lensFacing)
    LaunchedEffect(lensFacing) {
        val cameraProvider = context.getCameraProvider()
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraxSelector.build(),
                preview,
                imageAnalysis
            )
            preview.setSurfaceProvider(previewView.surfaceProvider)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Box(Modifier.fillMaxSize()){
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )
        HandLandmarkOverlay(
            detectionResults = helperFunctions.detectionResults.value,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun HandLandmarkOverlay(
    detectionResults: HandDetectionResult,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (detectionResults.landmarks.isEmpty()) return@Canvas

        val imageWidth = detectionResults.imageWidth
        val imageHeight = detectionResults.imageHeight

        if (imageWidth == 0 || imageHeight == 0) return@Canvas

        // Calculate scale factor for LIVE_STREAM mode
        // PreviewView is in FILL_START mode, so we need to scale up the landmarks
        val scaleFactor = maxOf(
            size.width / imageWidth.toFloat(),
            size.height / imageHeight.toFloat()
        )

        detectionResults.landmarks.forEach { handLandmarks ->
            // Draw connections using HandLandmarker.HAND_CONNECTIONS
            com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker.HAND_CONNECTIONS.forEach { connection ->
                val startPoint = handLandmarks[connection.start()]
                val endPoint = handLandmarks[connection.end()]

                drawLine(
                    color = Color(0xFF00FF00), // Green color
                    start = Offset(
                        startPoint.x() * imageWidth * scaleFactor,
                        startPoint.y() * imageHeight * scaleFactor
                    ),
                    end = Offset(
                        endPoint.x() * imageWidth * scaleFactor,
                        endPoint.y() * imageHeight * scaleFactor
                    ),
                    strokeWidth = 8f
                )
            }

            // Draw landmark points
            handLandmarks.forEach { landmark ->
                drawCircle(
                    color = Color.Yellow,
                    radius = 8f,
                    center = Offset(
                        landmark.x() * imageWidth * scaleFactor,
                        landmark.y() * imageHeight * scaleFactor
                    )
                )
            }
        }
    }
}

private suspend fun Context.getCameraProvider() : ProcessCameraProvider = suspendCoroutine{
    ProcessCameraProvider.getInstance(this).also { cameraProvider->

        cameraProvider.addListener(
            {
                it.resume(cameraProvider.get())
            },
            ContextCompat.getMainExecutor(this)
        )

    }
}


package com.samrudha.handdetector

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageProxy
import androidx.compose.runtime.mutableStateOf
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker

class HelperFunctions(
    val context: Context
) {

    private val cameraFacing = CameraSelector.LENS_FACING_FRONT

    var handLandmarker: HandLandmarker? = null
    private var _detectionResults = mutableStateOf(HandDetectionResult())
    val detectionResults: androidx.compose.runtime.State<HandDetectionResult> = _detectionResults


    fun modelInitialization(){
        try{
            val baseOptions = BaseOptions.builder()
                .setDelegate(Delegate.GPU)
                .setModelAssetPath("hand_landmarker.task")
                .build()
            val optionsBuilder = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setNumHands(2)
                .setMinHandDetectionConfidence(0.5f)
                .setMinHandPresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener { result, inputImage ->
                    // Handle detection results
                    _detectionResults.value = HandDetectionResult(
                        landmarks = result.landmarks(),
                        imageWidth = inputImage.width,
                        imageHeight = inputImage.height
                    )
                    result.landmarks().forEach { landmarks ->
                        Log.d("HandDetection", "Detected hand with ${landmarks.size} landmarks")
                    }
                }
                .setErrorListener { error ->
                    Log.e("HandDetection", "Hand detection error: ${error.message}")
                }

            handLandmarker = HandLandmarker.createFromOptions(context, optionsBuilder.build())
        }catch (e: Exception){
            Log.e("Error", "Error during model initialization: ${e.message}")
        }
    }


    fun run_LiveStream(
        imageProxy: ImageProxy,
        isFrontCamera : Boolean
    ){
        val frameTime = SystemClock.uptimeMillis()
        val bitmapBuffer = Bitmap
            .createBitmap(
                imageProxy.width,
                imageProxy.height,
                Bitmap.Config.ARGB_8888
            )

        imageProxy.use { bitmapBuffer.copyPixelsFromBuffer(imageProxy.planes[0].buffer) }
        imageProxy.close()

        val matrix = Matrix().apply {
            // Rotate the frame received from the camera to be in the same direction as it'll be shown
            postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())

            // flip image if user use front camera
            if (isFrontCamera) {
                postScale(
                    -1f,
                    1f,
                    imageProxy.width.toFloat(),
                    imageProxy.height.toFloat()
                )
            }
        }
        val rotatedBitmap = Bitmap.createBitmap(
            bitmapBuffer, 0, 0, bitmapBuffer.width, bitmapBuffer.height,
            matrix, true
        )
        val mpImage = BitmapImageBuilder(rotatedBitmap).build()


        handLandmarker?.detectAsync(mpImage,frameTime)

    }


    fun detectHand(imageProxy: ImageProxy){
        run_LiveStream(imageProxy,
            isFrontCamera = cameraFacing  == CameraSelector.LENS_FACING_FRONT)
    }

}
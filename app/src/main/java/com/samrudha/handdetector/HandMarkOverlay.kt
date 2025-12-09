//package com.samrudha.handdetector
//
//import androidx.compose.foundation.Canvas
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.graphics.Color
//
//// Add to MainActivity.kt
//@Composable
//fun HandLandmarkOverlay(
//    detectionResults: HandDetectionResult,
//    modifier: Modifier = Modifier
//) {
//    Canvas(modifier = modifier.fillMaxSize()) {
//        detectionResults.landmarks.forEach { handLandmarks ->
//            // Draw connections between landmarks
//            val connections = listOf(
//                // Thumb
//                0 to 1, 1 to 2, 2 to 3, 3 to 4,
//                // Index finger
//                0 to 5, 5 to 6, 6 to 7, 7 to 8,
//                // Middle finger
//                0 to 9, 9 to 10, 10 to 11, 11 to 12,
//                // Ring finger
//                0 to 13, 13 to 14, 14 to 15, 15 to 16,
//                // Pinky
//                0 to 17, 17 to 18, 18 to 19, 19 to 20
//            )
//
//            connections.forEach { (start, end) ->
//                val startPoint = handLandmarks[start]
//                val endPoint = handLandmarks[end]
//
//                drawLine(
//                    color = Color.Green,
//                    start = Offset(startPoint.x() * size.width, startPoint.y() * size.height),
//                    end = Offset(endPoint.x() * size.width, endPoint.y() * size.height),
//                    strokeWidth = 5f
//                )
//            }
//
//            // Draw landmark points
//            handLandmarks.forEach { landmark ->
//                drawCircle(
//                    color = Color.Red,
//                    radius = 8f,
//                    center = Offset(landmark.x() * size.width, landmark.y() * size.height)
//                )
//            }
//        }
//    }
//}

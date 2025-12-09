# Hand Detector - Android App

A real-time hand detection and landmark tracking Android application built with Jetpack Compose and Google MediaPipe. This app uses the device's front camera to detect hands and overlay skeletal landmarks in real-time.

![Hand Detection Demo](https://img.shields.io/badge/Platform-Android-green.svg)
![Language](https://img.shields.io/badge/Language-Kotlin-blue.svg)
![MinSDK](https://img.shields.io/badge/MinSDK-24-orange.svg)

## Features

- ✋ Real-time hand detection using Google MediaPipe
- 📹 Live camera preview with front-facing camera
- 🎯 21 hand landmark points detection per hand
- 🖼️ Visual overlay showing hand skeleton and landmarks
- 🎨 Color-coded visualization:
  - 🟡 Yellow dots for landmark points
  - 🟢 Green lines connecting landmarks
- 👥 Support for detecting up to 2 hands simultaneously
- ⚡ GPU-accelerated inference for optimal performance
- 🎭 Automatic image transformation for front camera (mirroring)

## Screenshots

The app displays:
- Real-time camera preview
- Hand landmarks overlaid on detected hands
- Connection lines forming the hand skeleton
- Smooth tracking across frames

## Technology Stack

### Core Technologies
- **Kotlin**: Modern Android development language
- **Jetpack Compose**: Declarative UI framework
- **CameraX**: Camera functionality
- **MediaPipe**: Hand landmark detection ML model

### Key Libraries

```gradle
// MediaPipe for hand detection
implementation("com.google.mediapipe:tasks-vision:latest.release")

// CameraX
implementation("androidx.camera:camera-core:1.3.1")
implementation("androidx.camera:camera-camera2:1.3.1")
implementation("androidx.camera:camera-view:1.3.1")
implementation("androidx.camera:camera-lifecycle:1.3.1")

// Jetpack Compose
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.activity:activity-compose")
```

## Project Structure

```
HandDetector/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/samrudha/handdetector/
│   │       │   ├── MainActivity.kt           # Entry point, handles permissions
│   │       │   ├── Camera.kt                 # Camera preview and overlay UI
│   │       │   ├── HelperFunctions.kt        # Hand detection logic
│   │       │   └── HandDetectionResult.kt    # Data class for results
│   │       ├── assets/
│   │       │   └── hand_landmarker.task      # MediaPipe ML model
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
└── README.md
```

## Requirements

### System Requirements
- **Android Studio**: Arctic Fox or newer
- **Gradle**: 8.0+
- **JDK**: 11

### Device Requirements
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Camera**: Front-facing camera required
- **Permissions**: Camera permission

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/HandDetector.git
cd HandDetector
```

### 2. Download MediaPipe Model

Download the hand landmark detection model:
- Model: `hand_landmarker.task`
- Place it in: `app/src/main/assets/hand_landmarker.task`
- Download from: [MediaPipe Hand Landmarker](https://developers.google.com/mediapipe/solutions/vision/hand_landmarker)

### 3. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Connect an Android device or start an emulator
4. Click Run (▶️) or use:

```bash
./gradlew installDebug
```

## Usage

### First Launch

1. **Grant Camera Permission**: The app will request camera permission on first launch
2. **Position Your Hand**: Hold your hand in front of the front camera
3. **View Detection**: See real-time hand landmarks overlaid on the camera preview

### Understanding the Overlay

The app displays 21 hand landmarks connected by lines:

- **Thumb**: Landmarks 0-4
- **Index Finger**: Landmarks 5-8
- **Middle Finger**: Landmarks 9-12
- **Ring Finger**: Landmarks 13-16
- **Pinky**: Landmarks 17-20
- **Palm**: Connections between finger bases

## Configuration

### Adjust Detection Parameters

In `HelperFunctions.kt`, you can modify:

```kotlin
.setNumHands(2)                              // Max number of hands to detect (1-2)
.setMinHandDetectionConfidence(0.5f)         // Confidence threshold (0.0-1.0)
.setMinHandPresenceConfidence(0.5f)          // Presence confidence (0.0-1.0)
.setMinTrackingConfidence(0.5f)              // Tracking confidence (0.0-1.0)
```

### Switch Camera

In `Camera.kt`, change the camera facing:

```kotlin
val lensFacing = CameraSelector.LENS_FACING_FRONT  // or LENS_FACING_BACK
```

Also update in `HelperFunctions.kt`:

```kotlin
private val cameraFacing = CameraSelector.LENS_FACING_FRONT  // or LENS_FACING_BACK
```

### Customize Overlay Colors

In `Camera.kt`, modify the overlay appearance:

```kotlin
// Line color and thickness
drawLine(
    color = Color(0xFF00FF00),  // Green
    strokeWidth = 8f
)

// Point color and size
drawCircle(
    color = Color.Yellow,
    radius = 10f
)
```

## Code Architecture

### MainActivity.kt
- Handles camera permission requests
- Initializes the camera preview
- Sets up Jetpack Compose UI

### Camera.kt
- Implements camera preview using CameraX
- Handles image analysis pipeline
- Renders hand landmark overlay using Canvas
- Manages coordinate transformation and scaling

### HelperFunctions.kt
- Initializes MediaPipe Hand Landmarker
- Processes camera frames
- Performs hand detection using ML model
- Manages image rotation and mirroring for front camera
- Updates detection results state

### HandDetectionResult.kt
- Data class storing detection results
- Contains landmark coordinates, image dimensions, and camera info

## Performance Optimization

The app includes several optimizations:

1. **GPU Acceleration**: Uses GPU delegate for faster inference
   ```kotlin
   .setDelegate(Delegate.GPU)
   ```

2. **Backpressure Strategy**: Keeps only the latest frame
   ```kotlin
   .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
   ```

3. **LIVE_STREAM Mode**: Optimized for real-time video processing
   ```kotlin
   .setRunningMode(RunningMode.LIVE_STREAM)
   ```

4. **Async Detection**: Non-blocking hand detection
   ```kotlin
   handLandmarker?.detectAsync(mpImage, frameTime)
   ```

## Troubleshooting

### Common Issues

**1. Overlay not aligned with hand**
- Ensure camera facing matches in both `Camera.kt` and `HelperFunctions.kt`
- Verify PreviewView scale type is set to `FILL_START`
- Check that image transformations are applied correctly

**2. No detection happening**
- Verify `hand_landmarker.task` exists in `assets/` folder
- Check LogCat for errors: `adb logcat | grep HandDetection`
- Ensure camera permission is granted
- Try adjusting confidence thresholds (lower values)

**3. App crashes on launch**
- Check camera permission in AndroidManifest.xml
- Verify MediaPipe dependency is properly added
- Ensure minimum SDK version is 24 or higher

**4. Poor detection accuracy**
- Ensure good lighting conditions
- Keep hand within camera frame
- Avoid motion blur (keep hand steady)
- Adjust confidence thresholds

### Debug Logging

Enable detailed logging to track detection:

```kotlin
Log.d("HandDetection", "Detected ${result.landmarks().size} hands")
```

View logs:
```bash
adb logcat -s HandDetection:D
```

## Permissions

Required permissions in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="true" />
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## Future Enhancements

Potential features to add:

- [ ] Gesture recognition (thumbs up, peace sign, etc.)
- [ ] Hand tracking metrics (velocity, acceleration)
- [ ] Recording and playback of hand movements
- [ ] Export landmark data to JSON/CSV
- [ ] Support for back camera
- [ ] Toggle between front and back camera
- [ ] Adjustable UI settings
- [ ] Dark/Light theme support
- [ ] Multi-language support

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

```
Copyright 2025

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## Acknowledgments

- **Google MediaPipe**: For the excellent hand landmark detection model
- **TensorFlow**: For the reference implementation
- **Android CameraX**: For the camera API
- **Jetpack Compose**: For the modern UI framework

## Resources

- [MediaPipe Hand Landmarker Documentation](https://developers.google.com/mediapipe/solutions/vision/hand_landmarker)
- [CameraX Documentation](https://developer.android.com/training/camerax)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [MediaPipe Examples](https://github.com/google/mediapipe)

## Support

For issues, questions, or contributions, please:
- Open an issue on GitHub
- Contact: samrudhakshirsagar@gmail.com

## Author

**Your Name**
- GitHub: [@samrudha01codespace](https://github.com/yourusername)
- Email: samrudhakshirsagar@gmail.com

---

**Made with ❤️ using Kotlin and MediaPipe**


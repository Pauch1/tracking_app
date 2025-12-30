# TrackingApp - Photo & Video Management

A modern Android application for capturing, organizing, and syncing photos and videos across devices using Google Drive.

## Features

### 📸 Capture
- Photo and video capture with CameraX
- Real-time camera preview
- Flash control and camera switching
- Automatic thumbnail generation

### 📤 Upload & Sync
- Upload photos/videos from gallery
- Background upload with WorkManager
- Wi-Fi only upload option
- Sync status indicators
- Google Drive integration (15GB free storage)

### 📅 Organization
- Timeline view with date grouping
- Calendar view with media indicators
- Collections/albums management
- Search by tags, notes, and dates
- "On This Day" memories

### 🔔 Smart Reminders
- Daily capture reminders
- Memory notifications ("On This Day")
- Customizable reminder times

### 🔐 Privacy & Security
- App lock with PIN/biometrics
- Location tagging (optional)
- Private folder support

### ☁️ Cloud Sync
- Google Drive integration
- Cross-device synchronization
- Automatic backup
- Storage quota monitoring

## Tech Stack

- **Language**: Kotlin 2.0
- **UI**: Jetpack Compose + Material 3 (Material You)
- **Architecture**: Clean Architecture + MVVM
- **DI**: Hilt
- **Database**: Room
- **Camera**: CameraX
- **Background**: WorkManager
- **Cloud**: Google Drive API
- **Auth**: Google Sign-In
- **Image Loading**: Coil
- **Serialization**: Kotlinx Serialization

## Project Structure

```
app/
├── src/main/java/com/trackingapp/
│   ├── data/
│   │   ├── local/
│   │   │   ├── dao/           # Room DAOs
│   │   │   ├── database/      # Room Database
│   │   │   ├── datastore/     # DataStore preferences
│   │   │   └── entity/        # Room entities
│   │   ├── remote/            # Google Drive service
│   │   ├── repository/        # Repository implementations
│   │   └── worker/            # WorkManager workers
│   ├── di/                    # Hilt dependency injection
│   ├── domain/
│   │   ├── model/             # Domain models
│   │   └── repository/        # Repository interfaces
│   └── presentation/
│       ├── common/components/ # Reusable UI components
│       ├── navigation/        # Navigation setup
│       ├── screens/           # UI screens
│       │   ├── calendar/
│       │   ├── camera/
│       │   ├── collections/
│       │   ├── detail/
│       │   ├── profile/
│       │   ├── search/
│       │   ├── settings/
│       │   ├── timeline/
│       │   └── upload/
│       └── theme/             # Material You theming
└── src/main/res/              # Resources
```

## Setup

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17+
- Android SDK 35

### Google Cloud Setup (Required for sync)

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Create a new project
3. Enable the Google Drive API
4. Configure OAuth consent screen
5. Create OAuth 2.0 Client ID (Android type)
6. Add your app's SHA-1 fingerprint
7. Download `google-services.json` and place in `app/` folder

### Build

```bash
# Clone the repository
git clone https://github.com/yourusername/TrackingApp.git
cd TrackingApp

# Build debug APK
./gradlew assembleDebug

# Run on connected device
./gradlew installDebug
```

## Permissions

The app requires the following permissions:
- **Camera**: For photo/video capture
- **Microphone**: For video audio recording
- **Storage**: For accessing and saving media
- **Location**: For geotagging (optional)
- **Network**: For cloud sync
- **Notifications**: For reminders

## Architecture

The app follows Clean Architecture with three main layers:

### Domain Layer
- Contains business logic
- Pure Kotlin models
- Repository interfaces
- No Android dependencies

### Data Layer
- Repository implementations
- Room database for local storage
- DataStore for preferences
- Google Drive service for cloud
- WorkManager for background tasks

### Presentation Layer
- Jetpack Compose UI
- ViewModels with StateFlow
- Material You dynamic theming
- Type-safe navigation

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)
- [CameraX](https://developer.android.com/training/camerax)
- [Google Drive API](https://developers.google.com/drive)

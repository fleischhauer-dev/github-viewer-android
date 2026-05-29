# GitHub Viewer - Android App with MVVM Architecture
## Project Description
Native Android application for exploring public GitHub repositories, built with a focus on clean architecture, modern Android practices and structured API integration.

## Key Features
- Search public GitHub repositories
- Filter search results
- View repository details
- Display owner information and avatars
- Open repositories and profiles in the browser

## Personal Contribution
Full responsibility for architecture, implementation and testing, including API integration, UI development and CI setup.

## Tech Stack
- Kotlin
- Jetpack Compose
- Kotlin Coroutines
- Retrofit
- Hilt
- Jetpack Navigation
- AppAuth / OAuth
- JUnit
- MockK
- Robolectric
- Espresso
- GitHub Actions / CI/CD

## Architecture & Patterns
- MVVM architecture
- Repository pattern for data abstraction
- Dependency Injection with Hilt
- Reactive UI updates using Kotlin Coroutines and StateFlow

## Setup & Start
### Prerequisites
- Android Studio (latest stable version)
- JDK 17+
- GitHub API token or OAuth configuration

### Steps
1. Clone the repository: `git clone https://github.com/fleischhauer-dev/github-viewer-android.git`
2. Open the project in Android Studio
3. Create the required configuration files from the provided templates:
   - `secrets.properties` at the repository root
   - `paid.secrets.properties` at the repository root
   - `auth_config.json` under `app/src/paid/res/raw`
4. Sync the Gradle project
5. Run the application on an emulator or Android device

## Testing
Basic unit and instrumentation tests are included.

- Unit tests: `src/test`
- Instrumentation tests: `src/androidTest`

Run tests using Android Studio or Gradle.

## Documentation
The project documentation can be found in the `01_documentation/` directory. 

## Additional Information
### Build Variants
The project includes two product flavors:

- `free`
- `paid`

The paid variant includes additional features such as GitHub authentication and extended UI functionality.

### Release Signing
- Release builds require a local `keystore.properties` file
- Copy `keystore.properties.example` to `keystore.properties` and configure the signing values
- The actual keystore file is not included in this repository
- Debug builds can be used for local development

### Tested On
- Android 13 (API 33)
- Google Pixel 3a

## Screenshots
The Screenshots below demonstrate the full functionality.

### Search, results and filter
<p align="center">
  <img src="./01_documentation/demo/search_and_results.png" width="200"/>
  <img src="./01_documentation/demo/search_and_filter.png" width="200"/>
</p>

### Detail View
<p align="center">
  <img src="./01_documentation/demo/detail_view.png" width="200"/>
</p>

### Login Flow
<p align="center">
  <img src="./01_documentation/demo/oauth_logged_out.png" width="150"/>
  <img src="./01_documentation/demo/oauth_github_login.png" width="150"/>
  <img src="./01_documentation/demo/oauth_github_consent.png" width="150"/>
  <img src="./01_documentation/demo/oauth_logged_in.png" width="150"/>
</p>
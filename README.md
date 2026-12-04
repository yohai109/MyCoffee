This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM), Server.

* [/composeApp](./composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./composeApp/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/iosApp](./iosApp/iosApp) contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

* [/shared](./shared/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./shared/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

### Build and Run Android Application

To build and run the development version of the Android app, use the run configuration from the run widget
in your IDE’s toolbar or build it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:assembleDebug
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:assembleDebug
  ```

### Build and Sign a Release App Bundle

Google Play requires Android App Bundles. Release signing material is never
committed; provide it in a git-ignored `keystore.properties` at the repository
root:

```properties
storeFile=/absolute/path/to/upload-keystore.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Alternatively set the `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`,
`ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` environment variables. When
both are present, `keystore.properties` wins. Relative `storeFile` paths in
`keystore.properties` resolve from the repository root.

#### App versioning

`versionCode` and `versionName` are no longer edited by hand:

- `versionCode` uses `GITHUB_RUN_NUMBER` in GitHub Actions, so every CI run
  gets a higher value. Local builds fall back to the commit count
  (`git rev-list --count HEAD`). Override with `-PversionCode=123`.
- `versionName` uses `-PversionName=1.2.3` (or the `VERSION_NAME` environment
  variable), then an exact `vX.Y.Z` tag on `HEAD`, then `0.0.0-dev`.

Both values are embedded in the APK/AAB manifest and can be checked after a
build:

```shell
# Debug APK (same versioning logic)
./gradlew :androidApp:assembleDebug
aapt dump badging androidApp/build/outputs/apk/debug/androidApp-debug.apk | head -1

# Release AAB (bundletool: https://github.com/google/bundletool/releases)
java -jar bundletool.jar dump manifest \
  --bundle androidApp/build/outputs/bundle/release/androidApp-release.aab |
  grep -oE 'versionCode="[^"]*"|versionName="[^"]*"'
```

Build the signed bundle with one command:

```shell
./gradlew :androidApp:bundleRelease
```

The bundle is written to
`androidApp/build/outputs/bundle/release/androidApp-release.aab`. Without
signing material the release build fails with a clear message; debug builds
are unaffected.

Native libraries must satisfy Play's 16 KB page-size requirement. See
[`docs/play/16kb-page-size.md`](docs/play/16kb-page-size.md) for the verified
result and the CI check.

#### Cutting a versioned release

1. Tag the commit and push the tag: `git tag -a v1.2.3 -m "MyCoffee 1.2.3"` then
   `git push origin v1.2.3`.
2. Run the `CI` workflow from the Actions tab with `version_name` set to
   `1.2.3` (or set the repository variable `VERSION_NAME`). The release job
   also runs automatically on every `master` push; without a tag or property
   those builds are named `0.0.0-dev`.
3. Download the `release-aab` artifact from the workflow run for Play Console.
   Each run has a new, higher `versionCode`; confirm the values in the run log
   or with the commands above.

### Build and Run Desktop (JVM) Application

To build and run the development version of the desktop app, use the run configuration from the run widget
in your IDE’s toolbar or run it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:run
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:run
  ```

### Build and Run Server

To build and run the development version of the server, use the run configuration from the run widget
in your IDE’s toolbar or run it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :server:run
  ```
- on Windows
  ```shell
  .\gradlew.bat :server:run
  ```

#### Server REST API

The `server` module exposes JSON endpoints for coffee stock and brew records:

- `GET /api/coffee`, `POST /api/coffee`
- `GET /api/coffee/{id}`, `PUT /api/coffee/{id}`, `DELETE /api/coffee/{id}`
- `GET /api/brews`, `POST /api/brews`
- `GET /api/brews/{id}`, `PUT /api/brews/{id}`, `DELETE /api/brews/{id}`
- `GET /api/export`, `POST /api/import`

The server stores data in a local Room database. Configure it with environment
variables:

| Variable | Default | Purpose |
| --- | --- | --- |
| `MYCOFFEE_HOST` | `127.0.0.1` | Bind address |
| `MYCOFFEE_PORT` | `8080` | Bind port |
| `MYCOFFEE_DB_PATH` | `coffee-server.db` | SQLite database path |
| `MYCOFFEE_API_TOKEN` | unset | Bearer token required by `/api` when set |
| `MYCOFFEE_CORS_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Comma-separated allowed origins |

There is no default token. When `MYCOFFEE_API_TOKEN` is set, every `/api`
request must send `Authorization: Bearer <token>`. When it is unset, the server
only starts on a loopback address; binding to a public address without a token
fails at startup. CORS origins are explicit, and wildcard origins are rejected.
The server does not terminate TLS; when exposing it beyond loopback, put it
behind a TLS-terminating reverse proxy.

The Android, iOS, and desktop clients do not connect to this API. The Android app
still declares no `INTERNET` permission and remains offline.

### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE’s toolbar or open the [/iosApp](./iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
## Running Tests

The project includes comprehensive UI tests for all platforms.

### Run All Tests
- on macOS/Linux
  ```shell
  ./gradlew test
  ```
- on Windows
  ```shell
  .\gradlew.bat test
  ```

### Run Tests for Specific Modules

**Common Tests** (shared across all platforms):
```shell
./gradlew :composeApp:allTests
```

**Android Tests**:
```shell
./gradlew :composeApp:testDebugUnitTest
```

**iOS Tests**:
```shell
./gradlew :composeApp:iosSimulatorArm64Test
```

**Desktop (JVM) Tests**:
```shell
./gradlew :composeApp:jvmTest
```

**Server Tests**:
```shell
./gradlew :server:test
```

**Shared Module Tests**:
```shell
./gradlew :shared:allTests
```

### Test Coverage

The test suite includes:
- **Common UI Tests**: Tests for all screens (Stock, Brew, Settings) and navigation
- **Android-specific Tests**: Tests for Android platform integration
- **iOS-specific Tests**: Tests for iOS platform integration
- **Desktop-specific Tests**: Tests for Desktop/JVM platform integration
- **Component Tests**: Tests for individual UI components like `StockItem`

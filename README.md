# Peko Partner Sample App

A Sample Android app that demonstrates how to setup the Peko SDK in your app.

> [!IMPORTANT]
> **You must implement token generation yourself.** Peko opens only with a token signed by your
> server, and this sample doesn't include that code. Until you add it, **Open Peko** shows a
> "No Peko token" message. See [Generate a token on your server](#4-generate-a-token-on-your-server).

- [Run the sample](#run-the-sample-app)
- [Add the SDK to your app](#add-the-sdk-to-your-app)

## Requirements

- `minSdk` 26 or higher
- `compileSdk` 36 or higher
- JDK 21 or higher to build the app
- Hilt. The SDK is built with Hilt 2.59.2.
- Android Gradle Plugin Version 9.+
- The URL of the Peko SDK package feed and an access token for it. Ask your Peko contact for both.

## Run the sample app

1. Add the feed URL and your access token to `~/.gradle/gradle.properties` (on Windows,
   `%USERPROFILE%\.gradle\gradle.properties`):

   ```properties
   PEKOSDK_ARTIFACTS_URL=<feed URL>
   PEKOSDK_PASSWORD=<your access token>
   ```

   Keep them out of the project folder so that they aren't committed.

2. Open the project in Android Studio and run `app`, or run:

   ```bash
   ./gradlew installDebug
   ```

To open Peko, [generate a token on your server](#4-generate-a-token-on-your-server) and return it from
[`PekoTokenProvider.kt`](app/src/main/java/com/peko/partnersample/PekoTokenProvider.kt).

To try Peko before your server is connected, pass a token you already have to a debug build:

```bash
./gradlew installDebug -PpekoTestToken=<token>
```

Tokens expire within minutes and work only once, so open Peko right after installing.

### Project files

| File | What it shows |
|------|---------------|
| [`settings.gradle.kts`](settings.gradle.kts) | The repositories the SDK needs |
| [`app/build.gradle.kts`](app/build.gradle.kts) | The SDK and Hilt dependencies |
| [`PartnerSampleApp.kt`](app/src/main/java/com/peko/partnersample/PartnerSampleApp.kt) | Initializing the SDK and setting its colors |
| [`colors.xml`](app/src/main/res/values/colors.xml) | Setting the colors of the card payment page |
| [`PekoTokenProvider.kt`](app/src/main/java/com/peko/partnersample/PekoTokenProvider.kt) | Where to request a token from your server |
| [`MainScreen.kt`](app/src/main/java/com/peko/partnersample/MainScreen.kt) | Opening Peko, handling the result and logging out |

## Add the SDK to your app

### 1. Add the repositories

In `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()

        // Add JitPack if not already present
        maven { url = uri("https://www.jitpack.io") }
        // Add Azure Artifacts Maven repository
        maven {
            url = uri(providers.gradleProperty("PEKOSDK_ARTIFACTS_URL").get())
            credentials {
                username = "azure"
                password = providers.gradleProperty("PEKOSDK_PASSWORD").get()
            }
        }
    }
}
```

### 2. Add the dependencies

In the root `build.gradle.kts`:

```kotlin
plugins {
    id("com.google.devtools.ksp") version "2.3.6" apply false
    id("com.google.dagger.hilt.android") version "2.59.2" apply false
}
```

In `app/build.gradle.kts`:

```kotlin
plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("com.pekopayment:pekosdk:1.02.03")

    implementation("com.google.dagger:hilt-android:2.59.2")
    ksp("com.google.dagger:hilt-android-compiler:2.59.2")
}
```

In `gradle.properties`, give Gradle at least 4 GB of memory:

```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
```

### 3. Initialize the SDK

Annotate your `Application` class with `@HiltAndroidApp` and choose the Peko environment in
`onCreate`:

```kotlin
@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PekoSdk.initialize(if (BuildConfig.DEBUG) PekoEnvironment.STAGING else PekoEnvironment.PRODUCTION)
    }
}
```

Register the class in `AndroidManifest.xml`:

```xml
<application android:name=".MyApplication">
</application>
```

| `PekoEnvironment` | Use it for |
|-------------------|------------|
| `STAGING` | Development and testing |
| `PRODUCTION` | The released app, with real payments |

- Call `initialize` in `Application.onCreate`, not in an activity. Android can restart your app
  directly on the Peko screen.
- The environment can't be changed until the app restarts. Calling `initialize` again with a
  different one throws an `IllegalStateException`.

#### Colors (optional)

By default, the Peko screens use Peko's own colors. To match your app, pass a `PekoAppearance` when you
initialize the SDK:

```kotlin
PekoSdk.initialize(
    environment = if (BuildConfig.DEBUG) PekoEnvironment.STAGING else PekoEnvironment.PRODUCTION,
    appearance = PekoAppearance(
        primary = Color(0xFF0069B1),
        primaryContainer = Color(0xFFE0EEF7),
        secondary = Color(0xFFE12E56),
        secondaryContainer = Color(0xFFFCE4EA),
        onSecondaryContainer = Color(0xFF8A1531),
        background = Color(0xFFF5F9FC),
        surfaceContainerLow = Color(0xFFF0F5F9),
        surfaceContainer = Color(0xFFEAF2F8),
        surfaceContainerHigh = Color(0xFFE3EDF5),
        surfaceContainerHighest = Color(0xFFDCE8F2),
        inverseSurface = Color(0xFF1F2D38),
    ),
)
```

- Every color is optional. The names match Material 3's color roles, such as `primary`, `background` and
  `onSurface`. The lighter shades follow `primary` and `secondary` unless you set them.
- `iconBrand`, `iconNavigateBack` and `iconClose` set the brand icons, the back arrow and the close icon
  of popups. They follow `primary` by default.
- Use light backgrounds. The Peko screens don't have a dark mode.

The card payment page takes its colors from resources instead. Override them in your app's `colors.xml`:

```xml
<color name="payment_sdk_pay_button_background_color">#FF0069B1</color>
<color name="payment_sdk_pay_button_text_color">#FFFFFFFF</color>
<color name="payment_sdk_progress_loader_color">#FF0069B1</color>
```

### 4. Generate a token on your server

> [!IMPORTANT]
> Generate and sign the token on your server, never in the app. Anyone can extract a private key from
> an APK and use it to sign in as your users.

Before you start, ask your Peko contact for your partner ID and issuer name, and send them your public
key. Never share your private key.

In the app, call your endpoint each time the user opens Peko. A token expires within minutes and works
only once, so don't store or reuse it. In this sample, the call belongs in
[`PekoTokenProvider.kt`](app/src/main/java/com/peko/partnersample/PekoTokenProvider.kt).

### 5. Open Peko

In Compose:

```kotlin
val scope = rememberCoroutineScope()
val pekoLauncher = rememberLauncherForActivityResult(PekoSdkContract()) { result ->
    when (result) {
        PekoSdkResult.Closed -> { /* The user left Peko */ }
        is PekoSdkResult.Failed -> { /* See result.error and result.ref */ }
    }
}

Button(
    onClick = {
        scope.launch {
            val token = fetchTokenFromYourServer()
            pekoLauncher.launch(token)
        }
    },
) {
    Text("Open Peko")
}
```

In an activity or fragment without Compose, use `registerForActivityResult(PekoSdkContract())`.

### 6. Handle errors

| `PekoSdkError` | Meaning |
|----------------|---------|
| `LOGIN_FAILED` | Sign-in didn't complete, for example because the token was rejected or there was no connection |
| `SESSION_EXPIRED` | The Peko session ended. Open Peko again with a new token |
| `ACCESS_REVOKED` | The user no longer has access to Peko |

`ref` is set when Peko rejected the sign-in. Include it when you report a problem to Peko.

### 7. Log out

End the Peko session when the user logs out of your app:

```kotlin
PekoSdk.logout(context) { /* Optional: the session is cleared */ }
```
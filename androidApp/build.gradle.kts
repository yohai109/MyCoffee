import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

fun gitOutput(vararg arguments: String): String? = runCatching {
    providers.exec {
        commandLine("git", *arguments)
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().takeIf { it.isNotEmpty() }
}.getOrNull()

val versionCodeProperty = providers.gradleProperty("versionCode").orNull?.takeIf { it.isNotBlank() }
val gitCommitCount = gitOutput("rev-list", "--count", "HEAD")?.toIntOrNull()
val ciRunNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull()
val appVersionCode =
    when {
        versionCodeProperty != null ->
            requireNotNull(versionCodeProperty.toIntOrNull()) {
                "versionCode must be an integer, got '$versionCodeProperty'."
            }
        ciRunNumber != null -> ciRunNumber
        gitCommitCount != null -> gitCommitCount
        else -> 1
    }
require(appVersionCode in 1..2_100_000_000) {
    "versionCode must be between 1 and 2100000000, got $appVersionCode."
}

val exactVersionTag = gitOutput("describe", "--tags", "--exact-match", "--match", "v[0-9]*")
val appVersionName =
    providers.gradleProperty("versionName").orNull?.takeIf { it.isNotBlank() }
        ?: providers.environmentVariable("VERSION_NAME").orNull?.takeIf { it.isNotBlank() }
        ?: exactVersionTag?.removePrefix("v")
        ?: "0.0.0-dev"

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties =
    Properties().apply {
        if (keystorePropertiesFile.isFile) {
            keystorePropertiesFile.inputStream().use(::load)
        }
    }

fun releaseSigningValue(
    propertyName: String,
    environmentVariable: String,
): String? = keystoreProperties.getProperty(propertyName)?.takeIf { it.isNotBlank() }
    ?: System.getenv(environmentVariable)?.takeIf { it.isNotBlank() }

val releaseSigningValues =
    mapOf(
        "storeFile" to releaseSigningValue("storeFile", "ANDROID_KEYSTORE_PATH"),
        "storePassword" to releaseSigningValue("storePassword", "ANDROID_KEYSTORE_PASSWORD"),
        "keyAlias" to releaseSigningValue("keyAlias", "ANDROID_KEY_ALIAS"),
        "keyPassword" to releaseSigningValue("keyPassword", "ANDROID_KEY_PASSWORD"),
    )
val missingReleaseSigningValues = releaseSigningValues.filterValues { it == null }.keys
val releaseKeystoreFile = releaseSigningValues["storeFile"]?.let(rootProject::file)
val releaseSigningError =
    when {
        missingReleaseSigningValues.isNotEmpty() ->
            "Release signing is not configured. Missing: ${missingReleaseSigningValues.joinToString(", ")}. " +
                "Add them to keystore.properties (git-ignored) or set ANDROID_KEYSTORE_PATH, " +
                "ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS and ANDROID_KEY_PASSWORD."
        releaseKeystoreFile?.isFile != true ->
            "Release keystore not found at '${releaseKeystoreFile?.path}'. " +
                "Set storeFile in keystore.properties or ANDROID_KEYSTORE_PATH to an existing keystore."
        else -> null
    }

val validateReleaseSigning by tasks.registering {
    group = "verification"
    description = "Fails when release signing material is missing."
    val signingError = releaseSigningError
    doLast {
        signingError?.let { throw GradleException(it) }
    }
}

tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.configureEach {
    dependsOn(validateReleaseSigning)
}

android {
    namespace = "com.yohai.mycoffee"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()

    defaultConfig {
        applicationId = "com.yohai.mycoffee"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        if (releaseSigningError == null) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = releaseSigningValues.getValue("storePassword")
                keyAlias = releaseSigningValues.getValue("keyAlias")
                keyPassword = releaseSigningValues.getValue("keyPassword")
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (releaseSigningError == null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.testExt.junit)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.compose.ui.test.junit4)
}

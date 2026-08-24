import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)

    id("com.google.devtools.ksp") version "2.0.21-1.0.27"
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")

if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { inputStream ->
        localProperties.load(inputStream)
    }
}

fun configValue(name: String): String {
    return localProperties.getProperty(name)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(name)?.trim().orEmpty()
}

val wacomSignatureLicense = configValue("WACOM_SIGNATURE_LICENSE")
val configuredApiBaseUrl = configValue("API_BASE_URL")
val debugApiBaseUrl = configuredApiBaseUrl.ifBlank { "http://10.0.2.2:5054/" }
val releaseApiBaseUrl = configuredApiBaseUrl.ifBlank { "https://invalid.invalid/" }

val releaseStoreFile = configValue("ANDROID_RELEASE_STORE_FILE")
val releaseStorePassword = configValue("ANDROID_RELEASE_STORE_PASSWORD")
val releaseKeyAlias = configValue("ANDROID_RELEASE_KEY_ALIAS")
val releaseKeyPassword = configValue("ANDROID_RELEASE_KEY_PASSWORD")
val releaseSigningConfigured = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { it.isNotBlank() }

fun String.escapeForBuildConfig(): String {
    return this
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
}

android {
    namespace = "com.steven.dynamicformdemo"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.steven.dynamicformdemo"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (releaseSigningConfigured) {
                storeFile = rootProject.file(releaseStoreFile)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "WACOM_SIGNATURE_LICENSE",
                "\"${wacomSignatureLicense.escapeForBuildConfig()}\""
            )
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${debugApiBaseUrl.escapeForBuildConfig()}\""
            )
        }

        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
            buildConfigField(
                "String",
                "WACOM_SIGNATURE_LICENSE",
                "\"${wacomSignatureLicense.escapeForBuildConfig()}\""
            )
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${releaseApiBaseUrl.escapeForBuildConfig()}\""
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = freeCompilerArgs + "-opt-in=kotlinx.serialization.InternalSerializationApi"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

val validateReleaseConfig by tasks.registering {
    group = "verification"
    description = "Fail closed when Android release configuration is missing or unsafe."

    doLast {
        require(configuredApiBaseUrl.isNotBlank()) {
            "API_BASE_URL must be configured for release builds."
        }
        require(configuredApiBaseUrl.startsWith("https://")) {
            "API_BASE_URL must use HTTPS for release builds."
        }
        require(configuredApiBaseUrl.endsWith("/")) {
            "API_BASE_URL must end with '/'."
        }
        require(wacomSignatureLicense.isNotBlank()) {
            "WACOM_SIGNATURE_LICENSE must be configured for release builds."
        }
        require(releaseStoreFile.isNotBlank()) {
            "ANDROID_RELEASE_STORE_FILE must be configured for release builds."
        }
        require(rootProject.file(releaseStoreFile).isFile) {
            "ANDROID_RELEASE_STORE_FILE must point to an existing keystore file."
        }
        require(releaseStorePassword.isNotBlank()) {
            "ANDROID_RELEASE_STORE_PASSWORD must be configured for release builds."
        }
        require(releaseKeyAlias.isNotBlank()) {
            "ANDROID_RELEASE_KEY_ALIAS must be configured for release builds."
        }
        require(releaseKeyPassword.isNotBlank()) {
            "ANDROID_RELEASE_KEY_PASSWORD must be configured for release builds."
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    dependsOn(validateReleaseConfig)
}

dependencies {
    implementation(files("libs/signaturesdk_2.4.aar"))
    implementation(files("libs/will-sdk-1.8.4.aar"))

    implementation("androidx.appcompat:appcompat:1.7.0")

    implementation("org.bitbucket.b_c:jose4j:0.5.2")
    implementation("com.madgag.spongycastle:bcpkix-jdk15on:1.58.0.0")
    implementation("com.madgag.spongycastle:bcpg-jdk15on:1.58.0.0")
    implementation("com.madgag.spongycastle:prov:1.58.0.0")
    implementation("com.madgag.spongycastle:core:1.58.0.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation("androidx.compose.material:material-icons-extended")

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.coroutines)

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    implementation("androidx.work:work-runtime-ktx:2.9.1")

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

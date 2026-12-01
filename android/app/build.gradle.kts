plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseKeystorePath = providers.environmentVariable("NYTD_ANDROID_KEYSTORE").orNull
val releaseStorePassword = providers.environmentVariable("NYTD_ANDROID_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("NYTD_ANDROID_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("NYTD_ANDROID_KEY_PASSWORD").orNull
val releaseSigningAvailable = listOf(
    releaseKeystorePath,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

android {
    namespace = "dev.nytweetdeck.android"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "dev.nytweetdeck.android"
        minSdk = 26
        targetSdk = 37
        versionCode = 20
        versionName = "0.7.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    signingConfigs {
        getByName("debug") {
            val stableDebugKey = rootProject.file("../.local/android-debug.keystore")
            if (stableDebugKey.isFile) {
                storeFile = stableDebugKey
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        if (releaseSigningAvailable) {
            create("release") {
                storeFile = file(requireNotNull(releaseKeystorePath))
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (releaseSigningAvailable) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    sourceSets["main"].assets.directories.add(
        rootProject.layout.projectDirectory.dir("../src/main/resources/x-api").asFile.absolutePath,
    )
    sourceSets["test"].resources.directories.add(
        rootProject.layout.projectDirectory.dir("../src/main/resources/x-api").asFile.absolutePath,
    )
    sourceSets["test"].resources.directories.add(
        rootProject.layout.projectDirectory.dir("../src/test/resources").asFile.absolutePath,
    )

    lint {
        // Dependabot管理のCompose/Coil/OkHttp更新はAPI 37とAGP 9.1以降を要求するため、37へ追随する。
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency")
    }

}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    val okHttpBom = platform("com.squareup.okhttp3:okhttp-bom:5.5.1")

    implementation(composeBom)
    implementation(okHttpBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.webkit:webkit:1.18.0")
    implementation("com.squareup.okhttp3:okhttp")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    // Coil 3.6はKotlin 2.4メタデータを含むためKotlin 2.4系とcompileSdk 37が必須。先にKotlinを上げてからCoilを更新する。
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation(okHttpBom)
    testImplementation("com.squareup.okhttp3:mockwebserver3")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty(
        "nytd.liveMetadataTest",
        System.getProperty("nytd.liveMetadataTest", "false"),
    )
}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.punkstore"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.punkstore.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 101
        versionName = "1.01"
    }
    val signingStoreFile = rootProject.file("app/release.keystore")
    val signingStorePassword = providers.environmentVariable("ANDROID_STORE_PASSWORD").orNull
    val signingKeyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").orNull
    val signingKeyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").orNull
    signingConfigs {
        create("stableRelease") {
            storeFile = signingStoreFile
            storePassword = signingStorePassword
            keyAlias = signingKeyAlias
            keyPassword = signingKeyPassword
        }
        // a fixed key kept in the repository: every build (CI, local, debug or release) is signed the same way, so updates install over each other
        create("fixed") {
            storeFile = rootProject.file("app/punkstore.keystore")
            storePassword = "punkstore"
            keyAlias = "punkstore"
            keyPassword = "punkstore"
        }
    }
    buildTypes {
        release {
            // shrinking removes the unused part of the icon set and the libraries (the APK was about three times as big); names are kept (see proguard-rules.pro)
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
            signingConfig = if (
                signingStoreFile.isFile &&
                !signingStorePassword.isNullOrBlank() &&
                !signingKeyAlias.isNullOrBlank() &&
                !signingKeyPassword.isNullOrBlank()
            ) signingConfigs.getByName("stableRelease") else if (rootProject.file("app/punkstore.keystore").isFile) signingConfigs.getByName("fixed") else signingConfigs.getByName("debug")
        }
        debug { if (rootProject.file("app/punkstore.keystore").isFile) signingConfig = signingConfigs.getByName("fixed") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // the APK sites (APKCombo, APKMirror, AN1 ...) are read as HTML
    implementation("org.jsoup:jsoup:1.18.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.google.zxing:core:3.5.3")
    implementation("com.gitlab.AuroraOSS:gplayapi:3.6.3")
    // the delivery data of Play (its compressed files) is read directly: its protobuf classes have to be on the compile path too (gplayapi keeps them to run time)
    implementation("com.google.protobuf:protobuf-javalite:4.34.1")
    testImplementation("junit:junit:4.13.2")
}

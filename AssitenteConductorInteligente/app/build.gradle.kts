plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.tuempresa.assitenteconductorinteligente"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tuempresa.assitenteconductorinteligente"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Dependencias base de tu proyecto
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // 🚗 CameraX (para detección facial con ML Kit)
    val camerax_version = "1.3.4"
    implementation("androidx.camera:camera-core:$camerax_version")
    implementation("androidx.camera:camera-camera2:$camerax_version")
    implementation("androidx.camera:camera-lifecycle:$camerax_version")
    implementation("androidx.camera:camera-view:1.3.0")

    // 🤖 ML Kit Face Detection
    implementation("com.google.mlkit:face-detection:16.1.5")

    // 🔄 Lifecycle (para LifecycleService)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-service:2.8.4")

    // 🌐 OkHttp para WebSocket
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // 🧩 (Opcional) Room si más adelante quieres guardar datos
    // implementation("androidx.room:room-runtime:2.6.1")
    // annotationProcessor("androidx.room:room-compiler:2.6.1")
}

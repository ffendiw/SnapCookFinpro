plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Ubah plugin google services ke format ID langsung agar tidak error jika TOML belum diset
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.snapcook"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.snapcook"
        minSdk = 24
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        viewBinding = true
        mlModelBinding = true// Biarkan true jika kamu pakai, tapi Compose jarang butuh ini
    }
}

dependencies {
    // --- STANDAR BAWAAN ANDROID ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // --- NAVIGATION ---
    implementation(libs.androidx.navigation.compose)

    // --- FIREBASE (Gunakan String manual agar pasti jalan) ---
    // Menggunakan BOM versi terbaru
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // --- ICON LENGKAP (Material Icons Extended) ---
    // Hapus duplikasi, pakai satu saja yang manual string ini:
    implementation("androidx.compose.material:material-icons-extended:1.7.5")
    implementation(libs.tensorflow.lite.support)
    implementation(libs.tensorflow.lite.metadata)

    // --- TESTING ---
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation("com.google.mlkit:image-labeling:17.0.7")
    implementation("io.coil-kt:coil-compose:2.4.0")
}
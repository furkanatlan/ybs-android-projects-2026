plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.roomexample"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.roomexample"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Room temel kütüphanesi
    implementation("androidx.room:room-runtime:2.8.4")

    // Room için otomatik kod üretimi
    ksp("androidx.room:room-compiler:2.8.4")

    // Coroutine ve Kotlin desteği
    implementation("androidx.room:room-ktx:2.8.4")

    // Activity içerisinde lifecycleScope kullanımı
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
}
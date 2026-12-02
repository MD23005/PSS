plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "dam.project.pss"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dam.project.pss"
        minSdk = 26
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
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("com.google.android.recaptcha:recaptcha:18.9.4")
    implementation("com.google.android.material:material:1.14.0")
    implementation("com.github.aritraroy:PinLockView:2.1.0") {
        exclude(group = "com.android.support")
    }

    // JPA / Persistence annotations support
    implementation("jakarta.persistence:jakarta.persistence-api:3.1.0")

    // Room Database
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Security & Encryption (BCrypt)
    implementation("at.favre.lib:bcrypt:0.10.2")

    // Retrofit & OkHttp (Red)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // WorkManager (Sincronización)
    implementation(libs.work.runtime)

    // Security Crypto (Android Keystore / EncryptedSharedPreferences)
    implementation(libs.security.crypto)

    // Lifecycle (ViewModel & LiveData)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
}

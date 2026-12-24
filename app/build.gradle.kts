plugins {
    alias(libs.plugins.android.application)
    // Kotlin itself comes from AGP 9's built-in Kotlin support; this plugin
    // only adds the Jetpack Compose compiler.
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.humantype.keyboard"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.humantype.keyboard"
        minSdk = 26
        targetSdk = 37
        versionCode = 3
        versionName = "0.3.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)

    implementation(libs.androidx.navigation.compose)

    // Asynchronous typing without blocking the main thread.
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}

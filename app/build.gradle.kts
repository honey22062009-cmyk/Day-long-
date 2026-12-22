plugins {
    id("com.android.application")
    // AGP 9.6 supplies Kotlin 2.5.0 through built-in Kotlin support.
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseVersionName = providers.gradleProperty("ubsVersionName").orElse("0.9.0").get()
val releaseVersionCode = providers.gradleProperty("ubsVersionCode").orElse("9000").get().toInt()

android {
    namespace = "dev.ubs.assistant"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "dev.ubs.assistant"
        minSdk = 26
        targetSdk = 36
        versionCode = releaseVersionCode
        versionName = releaseVersionName
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }


    signingConfigs {
        create("release") {
            val keyPath = System.getenv("UBS_SIGNING_KEYSTORE")
            if (!keyPath.isNullOrBlank()) {
                storeFile = file(keyPath)
                storePassword = System.getenv("UBS_SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("UBS_SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("UBS_SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Offline model runtime. Import a compatible .litertlm model separately.
    implementation("com.google.ai.edge.litertlm:litertlm-android:0.21.0")
    // Override LiteRT-LM's transitive Guava version to the patched release.
    implementation("com.google.guava:guava:33.7.2-android")

    debugImplementation("androidx.compose.ui:ui-tooling")
}

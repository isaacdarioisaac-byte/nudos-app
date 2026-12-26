import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val releaseKeystoreB64 = System.getenv("KEYSTORE_BASE64")
val vc = (project.findProperty("versionCode") as? String)?.toIntOrNull() ?: 1

android {
    namespace = "com.isaacbyte.nudosapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.isaacbyte.nudosapp"
        minSdk = 24
        targetSdk = 35
        versionCode = vc
        versionName = "1.0.0"
    }

    signingConfigs {
        if (!releaseKeystoreB64.isNullOrBlank()) {
            create("release") {
                val dir = System.getenv("RUNNER_TEMP") ?: "/tmp"
                val ks = file("$dir/nudos-release.p12")
                ks.parentFile.mkdirs()
                ks.writeBytes(Base64.getDecoder().decode(releaseKeystoreB64))
                storeFile = ks
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (!releaseKeystoreB64.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(bom)
    androidTestImplementation(bom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
}

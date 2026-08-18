import java.text.SimpleDateFormat
import java.util.Date

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "kh.com.deepal.cambodia.vannak.voicecommands"
    compileSdk = 34

    val codeVersion: Int = SimpleDateFormat("yyyyMMddHH").format(Date()).toInt()
    val releaseVersion = "1.0.0"

    defaultConfig {
        applicationId = "kh.com.deepal.cambodia.vannak.voicecommands"
        minSdk = 24
        targetSdk = 34
        versionCode = codeVersion
        versionName = releaseVersion
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    base {
        val appName = "Deepal Cambo Command"
        archivesName.set("${appName}-v${releaseVersion}-${codeVersion}")
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Room (local persistence for voice commands, replacing the static
    // strings.xml dataset so it can be created/read/updated/deleted at runtime)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
}

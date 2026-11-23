import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
}

val localProperties = Properties()
val propertiesFile = rootProject.file("local.properties")

if (propertiesFile.exists()) {
    propertiesFile.inputStream().use { input ->
        localProperties.load(input)
    }
}

android {
    namespace = "com.example.brisbane_ethan_s2531013"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.brisbane_ethan_s2531013"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "TRAFFIC_SCOTLAND_CLIENT_ID",
            "\"${localProperties.getProperty("TRAFFIC_SCOTLAND_CLIENT_ID", "")}\""
        )

        buildConfigField(
            "String",
            "TRAFFIC_SCOTLAND_CLIENT_KEY",
            "\"${localProperties.getProperty("TRAFFIC_SCOTLAND_CLIENT_KEY", "")}\""
        )

        manifestPlaceholders["MAPS_API_KEY"] =
            localProperties.getProperty("MAPS_API_KEY", "")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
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
    implementation(libs.play.services.maps)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
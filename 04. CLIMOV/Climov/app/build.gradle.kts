plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ec.edu.monster"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ec.edu.monster"
        minSdk = 24
        targetSdk = 37
        buildConfigField("String", "PAYARA_ORIGIN", "\"${providers.gradleProperty("payaraOrigin").orElse("https://localhost:8181").get()}\"")
        buildConfigField("String", "FED_CONTEXT", "\"${providers.gradleProperty("fedContext").orElse("/FedFutbol").get()}\"")
        buildConfigField("String", "TICKET_CONTEXT", "\"${providers.gradleProperty("ticketContext").orElse("/TicketPrem").get()}\"")
        buildConfigField("String", "FED_API", "\"${providers.gradleProperty("fedApi").orElse("https://localhost:8181/FedFutbol/api").get()}\"")
        buildConfigField("String", "TICKET_API", "\"${providers.gradleProperty("ticketApi").orElse("https://localhost:8181/TicketPrem/api").get()}\"")
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Starter for the shared module. Versions are placeholders: check the latest on your machine.
plugins {
    kotlin("multiplatform")
    id("com.android.library")
}

kotlin {
    androidTarget()
    iosX64(); iosArm64(); iosSimulatorArm64() // build on a Mac only; skip until iOS is decided

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:<version>")
            // Added in later slices: Ktor client (anonymous events and feedback), SQLDelight runtime
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>")
        }
    }
}

android {
    namespace = "dev.skylek.optimizer"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
}

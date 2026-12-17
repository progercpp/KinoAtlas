import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.androidLib)
    alias(libs.plugins.compose)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.serialization)
}

kotlin {
    jvm { compilerOptions.jvmTarget.set(JvmTarget.JVM_17) }
    android {
        namespace = "ru.kinoatlas.shared"
        compileSdk = 37
        minSdk = 24
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
        androidResources { enable = true }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "ru.kinoatlas.shared")
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.runtime)
            implementation(libs.foundation)
            implementation(libs.material)
            implementation(libs.resources)
            implementation(libs.coroutines)
            implementation(project(":core:domain"))
            implementation(project(":core:ui"))
            implementation(libs.koin)
            implementation(libs.lifecycle)
            implementation(libs.koinVm)
            implementation(libs.koinCompose)
            implementation(project(":core:db"))
            implementation(project(":core:network"))
            implementation(project(":features:main"))
            implementation(project(":features:detail"))
            implementation(project(":features:favorites"))
            implementation(project(":features:profile"))
            implementation(libs.navRuntime)
            implementation(libs.navUi)
            implementation(libs.navVm)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutinesTest)
        }
    }
}

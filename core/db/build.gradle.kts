import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.androidLib)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    jvm { compilerOptions.jvmTarget.set(JvmTarget.JVM_17) }
    android {
        namespace = "ru.kinoatlas.core.db"
        compileSdk = 37
        minSdk = 24
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines)
            implementation(project(":core:domain"))
            api(libs.room)
            api(libs.sqlite)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutinesTest)
            implementation(libs.roomTesting)
        }
    }
}

room { schemaDirectory("$projectDir/schemas") }

dependencies {
    listOf("Android", "Jvm", "IosArm64", "IosSimulatorArm64").forEach { target ->
        add("ksp$target", libs.roomCompiler)
    }
}

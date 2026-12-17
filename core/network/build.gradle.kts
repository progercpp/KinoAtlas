import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.androidLib)
    alias(libs.plugins.serialization)
}

kotlin {
    jvm { compilerOptions.jvmTarget.set(JvmTarget.JVM_17) }
    android {
        namespace = "ru.kinoatlas.core.network"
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
            implementation(libs.ktor)
            implementation(libs.ktorContent)
            implementation(libs.ktorJson)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutinesTest)
            implementation(libs.ktorMock)
        }
        androidMain.dependencies { implementation(libs.okhttp) }
        jvmMain.dependencies { implementation(libs.cio) }
        iosMain.dependencies { implementation(libs.darwin) }
    }
}

// The generated file is confined to build/. A blank key selects the local film collection.
val credentials = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}
val movieKey = providers.environmentVariable("KINOPOISK_API_KEY")
    .orElse(providers.gradleProperty("KINOPOISK_API_KEY"))
    .orElse(credentials.getProperty("KINOPOISK_API_KEY", ""))

val generateMovieConfig by tasks.registering {
    val destination = layout.buildDirectory.dir("generated/kinopoisk")
    inputs.property("key", movieKey)
    outputs.dir(destination)
    doLast {
        val token = movieKey.get().trim()
        require(token.all { it.isLetterOrDigit() || it in "-_." }) {
            "KINOPOISK_API_KEY must contain only the token, without quotes"
        }
        val file = destination.get().file("ru/kinoatlas/network/MovieConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText("package ru.kinoatlas.network\n\ninternal const val API_KEY = \"$token\"\n")
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generateMovieConfig) }

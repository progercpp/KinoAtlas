import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.composeCompiler)
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(libs.swing)
    testImplementation(kotlin("test"))
    testImplementation(project(":core:network"))
    testImplementation("org.jetbrains.compose.ui:ui-test-junit4-desktop:1.12.1")
}

compose.desktop {
    application {
        jvmArgs += listOf("--enable-native-access=ALL-UNNAMED")
        mainClass = "ru.kinoatlas.desktop.MainKt"
        nativeDistributions {
            packageName = "KinoAtlas"
            packageVersion = "1.0.0"
            modules("java.sql", "java.net.http", "jdk.crypto.ec")
        }
    }
}

// Desktop tests never touch the user's catalogue or preferences.
tasks.test {
    systemProperty("user.home", layout.buildDirectory.dir("test-home").get().asFile)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

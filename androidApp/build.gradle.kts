plugins {
    alias(libs.plugins.androidApp)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "ru.kinoatlas.android"
    compileSdk = 37
    defaultConfig {
        applicationId = "ru.kinoatlas.android"
        if (providers.gradleProperty("atlasUiTest").orNull == "true") {
            applicationIdSuffix = ".uitest"
        }
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    packaging.resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "META-INF/INDEX.LIST")
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.activity)
    implementation(libs.runtime)

    androidTestImplementation(project(":core:network"))
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.12.1")
}

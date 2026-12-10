// Top-level build file where you can add configuration options common to all sub-projects/modules.

// Con AGP 9 il supporto a Kotlin e' integrato e AGP porta con se' il Kotlin Gradle plugin 2.2.10.
// Per usare la versione di Kotlin del catalogo (2.4.20, richiesta da kotlinx-serialization 1.13)
// la si aggiunge al classpath della build, come indicato nelle note di rilascio di AGP 9.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

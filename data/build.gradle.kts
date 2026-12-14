import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo de datos (Kotlin puro): modelo de la pizzería y repositorio en memoria.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":utilidades"))
    implementation(libs.kotlinx.coroutines.core)
}

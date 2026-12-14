import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo Kotlin puro (sin dependencias de Android): validaciones y funciones reutilizables.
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

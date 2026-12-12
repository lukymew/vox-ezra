plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Os bindings Kotlin do UniFFI e o .so são gerados por `tools/prepare-android.sh` (não ficam no Git).
val generatedKotlin = layout.projectDirectory.dir("src/generated/kotlin")
val hostLibraryDir = rootProject.projectDir.resolve("../bindings/target/debug")

android {
    namespace = "com.voxezra.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.voxezra.app"
        minSdk = 26
        targetSdk = 35 // atualize para a exigência atual da Play Store antes de publicar
        versionCode = 1
        versionName = "0.1.0"
        // Só 64 bits ARM: em outros aparelhos o app nem instala (em vez de instalar e quebrar).
        ndk { abiFilters += "arm64-v8a" }
    }

    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    sourceSets.getByName("main").java.srcDir(generatedKotlin.asFile)

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    // No Android o JNA vem como .aar (traz o libjnidispatch); nos testes da JVM, como .jar.
    implementation(libs.jna) { artifact { type = "aar" } }
    testImplementation(libs.jna)
    testImplementation(libs.junit)
}

tasks.withType<Test>().configureEach {
    // Os testes de contrato carregam o libvox_ffi.so do Linux (compilado por tools/prepare-android.sh).
    systemProperty("jna.library.path", hostLibraryDir.absolutePath)
}

// Falha cedo, com uma mensagem clara, se os bindings ainda não foram gerados.
tasks.matching { it.name.startsWith("compile") && it.name.endsWith("Kotlin") }.configureEach {
    doFirst {
        check(generatedKotlin.asFile.resolve("com/voxezra/ffi/vox_ffi.kt").exists()) {
            "Bindings do UniFFI ausentes. Rode `bash tools/prepare-android.sh` na raiz do repositório."
        }
    }
}

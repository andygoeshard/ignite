import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

// ---------------------------------------------------------------------------
// Firma de release. Las credenciales NUNCA se versionan.
// Se leen, en este orden:
//   1. keystore.properties en la raíz del proyecto
//   2. ~/.ignite/keystore.properties
//   3. variables de entorno IGNITE_STORE_FILE, IGNITE_STORE_PASSWORD,
//      IGNITE_KEY_ALIAS, IGNITE_KEY_PASSWORD
// Ver docs/playstore.md.
// ---------------------------------------------------------------------------
val signingPropertiesFile: File? = listOf(
    rootProject.file("keystore.properties"),
    File(System.getProperty("user.home"), ".ignite/keystore.properties"),
).firstOrNull { it.isFile }

val signingProperties = Properties().apply {
    signingPropertiesFile?.inputStream()?.use { load(it) }
}

fun signingValue(key: String): String? =
    signingProperties.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: System.getenv("IGNITE_${key.uppercase()}")?.takeIf { it.isNotBlank() }

val releaseStoreFile: File? = signingValue("storeFile")?.let { raw ->
    val file = File(raw)
    if (file.isAbsolute) file else signingPropertiesFile?.parentFile?.resolve(raw) ?: rootProject.file(raw)
}

val hasReleaseSigning = releaseStoreFile?.isFile == true &&
    signingValue("storePassword") != null &&
    signingValue("keyAlias") != null &&
    signingValue("keyPassword") != null

if (!hasReleaseSigning) {
    logger.warn(
        "Release signing is not configured. Release artifacts will be unsigned. " +
            "See docs/playstore.md to create keystore.properties.",
    )
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.koin.core)
    implementation(libs.zxing.android.embedded)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "com.andyl.ignite"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.andyl.ignite"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 4
        versionName = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile!!
                storePassword = signingValue("storePassword")
                keyAlias = signingValue("keyAlias")
                keyPassword = signingValue("keyPassword")
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }
    buildTypes {
        release {
            // R8 + shrink de recursos: ~20-30% menos footprint y APK más chico.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}
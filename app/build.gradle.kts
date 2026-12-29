import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
val hasKeystoreFile = keystorePropertiesFile.exists()
if (hasKeystoreFile) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

android {
    namespace = "com.dreverrse.shurascript"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.dreverrse.shurascript"
        minSdk = 26
        targetSdk = 34
        versionCode = (project.findProperty("vcode") as String?)?.toIntOrNull() ?: 2
        versionName = (project.findProperty("vname") as String?) ?: "2.0.0"

        // Library segments live in a GitHub release (or any static host). Override at build time:
        // -PlibraryBase=https://host/path/  (must end with a slash).
        val libraryBase = (project.findProperty("libraryBase") as String?)
            ?: "https://github.com/dreverrse/mlbb-script-injector/releases/download/library/"
        buildConfigField("String", "LIBRARY_BASE_URL", "\"$libraryBase\"")
        buildConfigField("long", "BUILD_TIME_EPOCH", "${System.currentTimeMillis() / 1000L}L")
    }

    signingConfigs {
        if (hasKeystoreFile) {
            create("release") {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeType = "PKCS12"
            }
        }
    }

    buildTypes {
        release {
            // R8 strips Shizuku/compose dead code; the library lives out of band so shrinking only
            // touches our own code and the bundled catalog asset.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasKeystoreFile) signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        aidl = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    androidResources {
        // The catalog is plain text and should stay compressed; there are no zips in assets
        // any more — skin archives are fetched as ranges out of the library segments.
        noCompress += "library"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("dev.chrisbanes.haze:haze:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

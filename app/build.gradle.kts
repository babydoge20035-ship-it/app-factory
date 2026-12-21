plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// One stable key signs every build, so each new APK installs over the previous
// one. In CI the keystore is restored from repository secrets and its path
// arrives in KEYSTORE_PATH; nothing secret is stored in this public repo.
// (A local build can still point KEYSTORE_PATH at a keystore of its own.)
val keystorePath = System.getenv("KEYSTORE_PATH")
val sideloadKeystore = keystorePath?.let { rootProject.file(it) } ?: rootProject.file("signing/sideload.jks")

android {
    namespace = "com.mohamed.appfactory"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mohamed.appfactory"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "1.2.1"
    }

    signingConfigs {
        create("sideload") {
            if (sideloadKeystore.exists()) {
                storeFile = sideloadKeystore
                storePassword = System.getenv("APPFACTORY_STORE_PASSWORD") ?: "appfactory-sideload"
                keyAlias = System.getenv("APPFACTORY_KEY_ALIAS") ?: "sideload"
                keyPassword = System.getenv("APPFACTORY_KEY_PASSWORD") ?: "appfactory-sideload"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (sideloadKeystore.exists()) {
                signingConfigs.getByName("sideload")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("failed", "passed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStackTraces = true
        showStandardStreams = true
    }
}

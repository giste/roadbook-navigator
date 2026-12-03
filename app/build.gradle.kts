import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Generates the serializers of the type-safe navigation routes.
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    // Lists the open-source libraries the app ships, with their licences, for the About screen.
    alias(libs.plugins.aboutlibraries)
}

/**
 * The release signing key, from `keystore.properties` in the project root: `storeFile`,
 * `storePassword`, `keyAlias` and `keyPassword`. The file and the keystore hold secrets, so they
 * are never committed (see `.gitignore`). Without the file, release builds are left unsigned, so
 * any machine can still build and test the project.
 */
val releaseKeystoreProperties: Properties? = rootProject.file("keystore.properties")
    .takeIf { it.exists() }
    ?.let { file -> Properties().apply { file.inputStream().use(::load) } }

android {
    namespace = "dev.giste.roadbooknavigator"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "dev.giste.roadbooknavigator"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystoreProperties != null) {
            create("release") {
                storeFile = file(releaseKeystoreProperties.getProperty("storeFile"))
                storePassword = releaseKeystoreProperties.getProperty("storePassword")
                keyAlias = releaseKeystoreProperties.getProperty("keyAlias")
                keyPassword = releaseKeystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // A package of its own, so a debug build installs next to the release one instead of
            // replacing it (they are signed with different keys). Its launcher label comes from
            // src/debug/res.
            applicationIdSuffix = ".debug"
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        // Robolectric needs the merged resources to resolve strings in Compose UI tests.
        unitTests.isIncludeAndroidResources = true
    }
    buildFeatures {
        compose = true
        // BuildConfig.VERSION_NAME, shown on the About screen.
        buildConfig = true
    }
}

aboutLibraries {
    // Never reach the network while building: the licence texts come from `aboutlibraries/`.
    offlineMode = true
    collect {
        // The texts of the licences the app's libraries use, and corrections to their metadata.
        configPath = file("aboutlibraries")
    }
    license {
        // A library under any other licence fails the build, so its text is added first.
        strictMode = com.mikepenz.aboutlibraries.plugin.StrictMode.FAIL
        allowedLicenses.addAll("Apache-2.0", "BSD-3-Clause", "LGPL-3.0-or-later")
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":location"))
    implementation(project(":map"))
    implementation(project(":odometer"))
    implementation(project(":roadbook"))
    // Stores and provides the settings of every module (AGENTS.md §4.4).
    implementation(project(":settings"))

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    // hiltViewModel(), to get the dashboard's ViewModel from Hilt in a composable.
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    // Moves between the dashboard and the settings screen, with type-safe routes.
    implementation(libs.androidx.navigation.compose)
    // WorkManager runs :map's downloads. The app configures it with Hilt's worker factory, so the
    // workers of every module are injected.
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    // Reads the list of open-source libraries the AboutLibraries plugin generates.
    implementation(libs.aboutlibraries.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    // Runs the Compose UI tests on the JVM.
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // Runs the app's real Hilt graph in the integration tests, on Robolectric.
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.compiler)
    // A WorkManager for the integration tests, which run on Hilt's test application.
    testImplementation(libs.androidx.work.testing)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val liftVersionProperties = Properties().apply {
    rootProject.file("version.properties").inputStream().use { load(it) }
}
val liftSigningKeystore = file("${System.getProperty("user.home")}/.config/lift/lift-release.jks")
val liftSigningPasswordFile = file("${System.getProperty("user.home")}/.config/lift/release-store.pass")
val liftSigningAvailable = liftSigningKeystore.isFile && liftSigningPasswordFile.isFile
val liftStableSigningRequired = providers.gradleProperty("lift.requireStableSigning")
    .map(String::toBoolean)
    .getOrElse(false)

android {
    namespace = "com.juan.lift"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.juan.lift"
        minSdk = 31
        targetSdk = 36
        versionCode = liftVersionProperties.getProperty("VERSION_CODE")?.toIntOrNull()
            ?: throw GradleException("VERSION_CODE inválido en version.properties.")
        versionName = liftVersionProperties.getProperty("VERSION_NAME")?.takeIf { it.isNotBlank() }
            ?: throw GradleException("VERSION_NAME inválido en version.properties.")
        buildConfigField(
            "String",
            "GITHUB_LATEST_RELEASE_API_URL",
            "\"https://api.github.com/repos/Juanpablo24-06/lift-ai-fitness-android/releases/latest\"",
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val liftStableSigning = if (liftSigningAvailable) {
        signingConfigs.create("liftStable") {
            storeFile = liftSigningKeystore
            storePassword = liftSigningPasswordFile.readText().trim()
            keyAlias = "lift-release"
            keyPassword = storePassword
        }
    } else {
        null
    }

    buildTypes {
        debug {
            if (liftStableSigning != null) {
                signingConfig = liftStableSigning
            }
        }
        release {
            signingConfig = liftStableSigning
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

gradle.taskGraph.whenReady {
    val requiresReleaseSigning = allTasks.any { task ->
        task.project == project && task.name.matches(
            Regex(
                "(assemble|bundle|install|package|validateSigning)Release(AndroidTest)?",
                RegexOption.IGNORE_CASE,
            ),
        )
    }
    if ((requiresReleaseSigning || liftStableSigningRequired) && !liftSigningAvailable) {
        throw GradleException(
            "No se puede generar una compilación de Lift: falta la firma estable local en " +
                "~/.config/lift/lift-release.jks o ~/.config/lift/release-store.pass.",
        )
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

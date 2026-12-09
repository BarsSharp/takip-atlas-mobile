plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// The same permanent APK key is injected by CI secrets. Never commit the keystore.
val atlasSigningPath = providers.environmentVariable("ATLAS_KEYSTORE_PATH").orNull
val atlasSigningPassword = providers.environmentVariable("ATLAS_SIGN_PASSWORD").orNull
val atlasSigningReady = !atlasSigningPath.isNullOrBlank() && !atlasSigningPassword.isNullOrBlank()

android {
    namespace = "com.takipatlas.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.takipatlas.mobile"
        minSdk = 29
        targetSdk = 35
        versionCode = 6
        versionName = "0.2.4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (atlasSigningReady) {
            create("atlasPermanent") {
                storeFile = file(atlasSigningPath!!)
                storePassword = atlasSigningPassword
                keyAlias = "atlas-mobile"
                keyPassword = atlasSigningPassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (atlasSigningReady) signingConfig = signingConfigs.getByName("atlasPermanent")
        }
        release { isMinifyEnabled = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime)
    implementation(libs.androidx.webkit)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit4)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

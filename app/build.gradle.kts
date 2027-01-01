plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.kazemieh.vajehban"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.kazemieh.vajehban"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(project(":core:common"))
    implementation(project(":core:storage"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:domain"))
    implementation(project(":core:preferences"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.components.resources)
    implementation(libs.kotlinx.datetime)
    implementation(libs.koin.core)
    implementation(libs.koin.android)
}

val copyKmpComposeResourcesForAndroid by tasks.registering(Copy::class) {
    dependsOn(
        ":composeApp:jvmProcessResources",
        ":core:designsystem:jvmProcessResources",
        ":feature-share:dictionary:jvmProcessResources",
    )
    from(project(":composeApp").layout.buildDirectory.dir("processedResources/jvm/main"))
    from(project(":core:designsystem").layout.buildDirectory.dir("processedResources/jvm/main"))
    from(project(":feature-share:dictionary").layout.buildDirectory.dir("processedResources/jvm/main"))
    into(layout.buildDirectory.dir("generated/kmpComposeResources/android"))
}

android.sourceSets["main"].assets.srcDir(
    layout.buildDirectory.dir("generated/kmpComposeResources/android").get().asFile
)

tasks.configureEach {
    if (
        (name.startsWith("merge") && name.endsWith("Assets")) ||
        name.contains("lint", ignoreCase = true)
    ) {
        dependsOn(copyKmpComposeResourcesForAndroid)
    }
}

import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinx.serialization)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.kazemieh.vajehban.composeapp.generated.resources"
}

kotlin {
    androidLibrary {
        namespace = "com.kazemieh.vajehban.composeapp"
        compileSdk = 36
        minSdk = 24
    }

    val xcfName = "VajehbanKit"
    iosX64 {
        binaries.framework {
            baseName = xcfName
            binaryOption("bundleId", "com.kazemieh.vajehban.kit")
            linkerOpts("-lsqlite3")
        }
    }
    iosArm64 {
        binaries.framework {
            baseName = xcfName
            binaryOption("bundleId", "com.kazemieh.vajehban.kit")
            linkerOpts("-lsqlite3")
        }
    }
    iosSimulatorArm64 {
        binaries.framework {
            baseName = xcfName
            binaryOption("bundleId", "com.kazemieh.vajehban.kit")
            linkerOpts("-lsqlite3")
        }
    }

    jvm()

    js {
        browser()
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm("sql.js", "1.13.0"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.appcompat)
            implementation(libs.koin.android)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.material.icons.core)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.kermit)

            implementation(project(":core:common"))
            implementation(project(":core:domain"))
            implementation(project(":core:data"))
            implementation(project(":core:database"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:preferences"))
            implementation(project(":core:network"))
            implementation(project(":core:storage"))
            implementation(project(":core:leitner"))
            implementation(project(":core:drill"))
            implementation(project(":core:linguistics"))
            implementation(project(":core:audio"))
            implementation(project(":feature-container:home"))
            implementation(project(":feature-container:onboarding"))
            implementation(project(":feature-share:leitner"))
            implementation(project(":feature-share:addword"))
            implementation(project(":feature-share:review"))
            implementation(project(":feature-share:wordbag"))
            implementation(project(":feature-share:exam"))
            implementation(project(":feature-share:dictionary"))
            implementation(project(":feature-share:practice"))
            implementation(project(":feature-share:lessons"))
            implementation(project(":feature-share:library"))
            implementation(project(":feature-share:notes"))
            implementation(project(":feature-share:ai-chat"))
            implementation(project(":feature-share:stats"))
            implementation(project(":feature-share:settings"))
            implementation(project(":feature-share:courses"))
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
        jvmTest.dependencies {
            implementation(libs.compose.uiTest)
            implementation(libs.russhwolf.settings)
            implementation(libs.russhwolf.settings.test)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.kazemieh.vajehban.MainKt"
        nativeDistributions {
            modules("java.sql", "jdk.crypto.ec")
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.kazemieh.vajehban"
            packageVersion = "1.0.0"
            macOS { infoPlist { extraKeysRawXml = "<key>NSMicrophoneUsageDescription</key><string>برای ضبط و شنیدن تلفظ خود در تمرین گفتاری</string>" } }
        }
    }
}

// The desktop driver and multiplatform-settings use these roots at process startup.
// Keep UI test data separate from the running desktop app and from earlier runs.
tasks.withType<Test>().configureEach {
    systemProperty("vajehban.viewport", providers.gradleProperty("redesignViewport").getOrElse("reference"))
    // The outer coroutine test wraps all theme changes and image captures in one run.
    systemProperty("kotlinx.coroutines.test.default_timeout", "360s")
    doFirst {
        val home = temporaryDir.resolve("app-home")
        home.deleteRecursively()
        home.mkdirs()
        systemProperty("user.home", home.absolutePath)
        systemProperty("java.util.prefs.userRoot", home.resolve("prefs").absolutePath)
    }
}

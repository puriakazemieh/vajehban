plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    androidLibrary {
        namespace = "com.kazemieh.vajehban.data"
        compileSdk = 36
        minSdk = 24
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    js { browser() }
    jvm()

    sourceSets {
        androidMain { kotlin.srcDir("src/jvmAndroidMain/kotlin") }
        jvmMain { kotlin.srcDir("src/jvmAndroidMain/kotlin") }
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:domain"))
            implementation(project(":core:data-contract"))
            implementation(project(":core:preferences"))
            implementation(project(":core:network"))
            implementation(project(":core:storage"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.core)
            implementation(libs.kermit)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

val studyPackExport = kotlin.jvm().compilations.getByName("main")

tasks.register<JavaExec>("exportStudyPack") {
    group = "content"
    description = "Export the bundled curriculum as an unsigned study pack candidate."
    dependsOn(studyPackExport.compileTaskProvider)
    mainClass.set("com.kazemieh.vajehban.data.ExportStudyPackKt")
    classpath(studyPackExport.output.allOutputs, studyPackExport.runtimeDependencyFiles)
    doFirst {
        val output = providers.gradleProperty("studyPackOutput").orNull
        val version = providers.gradleProperty("studyPackVersion").orNull
        require(output != null && version != null) { "Set -PstudyPackOutput and -PstudyPackVersion" }
        args(rootProject.file(output).absolutePath, version)
    }
}

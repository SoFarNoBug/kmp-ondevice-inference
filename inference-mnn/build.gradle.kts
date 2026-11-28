import com.vanniktech.maven.publish.SonatypeHost
import java.util.Properties

plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("com.vanniktech.maven.publish")
}

val mavenVersion: String = findProperty("mavenVersion") as? String
    ?: findProperty("MAVEN_VERSION") as? String
    ?: "0.1.0-SNAPSHOT"
val groupId: String = findProperty("groupId") as? String
    ?: findProperty("GROUP_ID") as? String
    ?: "io.github.sofarnobug"

group = groupId
version = mavenVersion

val nativeAndroidDir = rootProject.file("inference-mnn-native/android")
val prebuiltInclude = File(nativeAndroidDir, "prebuilt/include/llm/llm.hpp")
val prebuiltLib = File(nativeAndroidDir, "prebuilt/jniLibs/arm64-v8a/libMNN.so")
val mnnPrebuiltReady = prebuiltInclude.isFile && prebuiltLib.isFile

val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}
val mnnModelPath: String = localProps.getProperty("mnn.model.path", "")

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8)
        }
        publishLibraryVariants("release")
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        // Default hierarchy already provides iosMain; stub lives under src/iosMain.
        commonMain.dependencies {
            api(project(":inference-core"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
        }
        androidMain.dependencies { }
        val androidInstrumentedTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
                implementation("androidx.test.ext:junit:1.2.1")
                implementation("androidx.test:runner:1.6.2")
            }
        }
    }
}

android {
    namespace = "com.jlj.kmp.inference.mnn"
    ndkVersion = "30.0.16248370"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }
    buildToolsVersion = "36.0.0"
    defaultConfig {
        minSdk = 21
        buildConfigField("boolean", "MNN_PREBUILT_READY", mnnPrebuiltReady.toString())
        buildConfigField("String", "MNN_MODEL_PATH", "\"${mnnModelPath.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        if (mnnPrebuiltReady) {
            externalNativeBuild {
                cmake {
                    cppFlags += listOf("-std=c++17", "-frtti", "-fexceptions")
                    arguments += listOf("-DANDROID_STL=c++_shared")
                }
            }
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    sourceSets.getByName("main").jniLibs.srcDir(File(nativeAndroidDir, "prebuilt/jniLibs"))
    if (mnnPrebuiltReady) {
        externalNativeBuild {
            cmake {
                path = File(nativeAndroidDir, "CMakeLists.txt")
                // Use Kitware CMake from local.properties cmake.dir (SDK cmake optional).
                version = "4.4.4"
            }
        }
    }
}

mavenPublishing {
    coordinates(groupId, "inference-mnn", project.version.toString())
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
    if (findProperty("skipSign") != "true" && System.getenv("SKIP_SIGN") != "1") {
        signAllPublications()
    }
    pom {
        name.set("inference-mnn")
        description.set("MNN Provider for KMP on-device inference runtime")
        url.set("https://github.com/SoFarNoBug/kmp-ondevice-inference")
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id.set("sofarnobug")
                name.set("SoFarNoBug")
            }
        }
        scm {
            url.set("https://github.com/SoFarNoBug/kmp-ondevice-inference")
        }
    }
}

tasks.register("printMnnNativeStatus") {
    doLast {
        logger.lifecycle("mnnPrebuiltReady=$mnnPrebuiltReady")
        logger.lifecycle("mnn.model.path=${mnnModelPath.ifEmpty { "(empty)" }}")
    }
}

/**
 * llvm-strip --strip-debug on prebuilt jniLibs (libc++_shared / libMNN / …).
 * Keeps first-run copies under jniLibs/arm64-v8a/.unstripped/.
 */
tasks.register("stripMnnPrebuiltJni") {
    group = "build"
    description = "strip-debug prebuilt arm64 .so under inference-mnn-native"
    onlyIf { mnnPrebuiltReady }
    doLast {
        val jniDir = File(nativeAndroidDir, "prebuilt/jniLibs/arm64-v8a")
        val sos = jniDir.listFiles()?.filter { it.isFile && it.name.endsWith(".so") }.orEmpty()
        if (sos.isEmpty()) {
            logger.lifecycle("stripMnnPrebuiltJni: no .so under ${jniDir.path}")
            return@doLast
        }
        val ndkDirProp = localProps.getProperty("ndk.dir")?.trim().orEmpty()
        val ndkRoot = when {
            ndkDirProp.isNotEmpty() -> File(ndkDirProp)
            else -> File(localProps.getProperty("sdk.dir"), "ndk/${android.ndkVersion}")
        }
        val prebuiltRoots = listOf(
            "windows-x86_64",
            "darwin-arm64",
            "darwin-x86_64",
            "linux-x86_64",
        )
        val stripExe = prebuiltRoots.asSequence().map { host ->
            val base = File(ndkRoot, "toolchains/llvm/prebuilt/$host/bin")
            listOf(File(base, "llvm-strip.exe"), File(base, "llvm-strip"))
        }.flatten().firstOrNull { it.isFile }
            ?: error("llvm-strip not found under NDK: ${ndkRoot.absolutePath}")

        val backupDir = File(jniDir, ".unstripped")
        backupDir.mkdirs()
        sos.forEach { so ->
            val bak = File(backupDir, so.name)
            if (!bak.isFile) {
                so.copyTo(bak, overwrite = false)
                logger.lifecycle("stripMnnPrebuiltJni: backup ${so.name}")
            }
            val before = so.length()
            exec {
                commandLine(stripExe.absolutePath, "--strip-debug", so.absolutePath)
            }
            logger.lifecycle(
                "stripMnnPrebuiltJni: ${so.name} %.2f MB -> %.2f MB".format(
                    before / (1024.0 * 1024.0),
                    so.length() / (1024.0 * 1024.0),
                ),
            )
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("stripMnnPrebuiltJni")
}

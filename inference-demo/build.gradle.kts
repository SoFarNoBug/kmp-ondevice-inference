plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val modelSrcDir = rootProject.file(".deps/models/MNN-Pocket-0.3B-MNN")
val modelAssetDir = file("src/main/assets/mnn-model")
val modelFiles = listOf(
    "config.json",
    "llm.mnn",
    "llm.mnn.weight",
    "tokenizer.mtok",
    "llm_config.json",
)

tasks.register("syncMnnModelAssets") {
    group = "build"
    description = "Copy Pocket-0.3B-MNN from .deps into Demo assets (gitignored)"
    inputs.dir(modelSrcDir)
    outputs.dir(modelAssetDir)
    doLast {
        if (!modelSrcDir.isDirectory) {
            throw GradleException(
                "Missing model dir: ${modelSrcDir.absolutePath}\n" +
                    "Download first, e.g.:\n" +
                    "  modelscope download --model MNN/MNN-Pocket-0.3B-MNN --local_dir .deps/models/MNN-Pocket-0.3B-MNN",
            )
        }
        modelAssetDir.mkdirs()
        modelFiles.forEach { name ->
            val src = File(modelSrcDir, name)
            if (!src.isFile) {
                throw GradleException("Missing model file: ${src.absolutePath}")
            }
            val dst = File(modelAssetDir, name)
            src.copyTo(dst, overwrite = true)
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn("syncMnnModelAssets")
}

android {
    namespace = "com.jlj.kmp.inference.demo"
    compileSdk {
        version = release(37) {
            minorApiLevel = 0
        }
    }
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "com.jlj.kmp.inference.demo"
        minSdk = 21
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    androidResources {
        noCompress += listOf("weight", "mnn", "mtok", "json")
    }
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation(project(":inference-mnn"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.coroutines.android)
    debugImplementation(libs.compose.ui.tooling)
}

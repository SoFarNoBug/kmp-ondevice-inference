/**
 * Ohos / KBA composite includeBuild entry.
 *
 * Main settings publishes Android/iOS with stock Kotlin (no ohosArm64).
 * Hosts that need Ohos should includeBuild this directory so modules load
 * `build.ohos.gradle.kts`.
 */
pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
        mavenLocal()
        maven { url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal()
        maven { url = uri("https://mirrors.tencent.com/nexus/repository/maven-tencent/") }
    }
}

rootProject.name = "kmp-ondevice-inference-ohos"

include(":inference-core")
project(":inference-core").projectDir = file("../inference-core")
project(":inference-core").buildFileName = "build.ohos.gradle.kts"

include(":inference-mnn")
project(":inference-mnn").projectDir = file("../inference-mnn")
project(":inference-mnn").buildFileName = "build.ohos.gradle.kts"

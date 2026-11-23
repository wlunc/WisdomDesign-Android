import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "io.github.wlunc.wisdom.demo"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.wlunc.wisdom.demo"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets["main"].java.srcDir("../ai/skill-provider/templates/task-list")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(project(":wisdom-ui"))
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.activity.compose)

    // t6（captain 授权追加）：androidTest 覆盖 iOS 14 条核心用例；版本随 composeBom（ui-test 1.11.4）。
    androidTestImplementation(composeBom)
    androidTestImplementation(project(":wisdom-ui"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestDebugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation(libs.junit)
}
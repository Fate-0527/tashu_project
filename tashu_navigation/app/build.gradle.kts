// app/build.gradle.kts
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// 🔑 local.properties / 환경변수에서 API 키 읽기
//  └ gradleLocalProperties는 providers 인자를 함께 넘겨야 함
val props = gradleLocalProperties(rootDir, providers)
val NAV_KEY: String = props.getProperty("NAVIGATION_API_KEY")
    ?: System.getenv("NAVIGATION_API_KEY")
    ?: ""

android {
    namespace = "com.example.navigation"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.navigation"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 🔽 Manifest에 치환 주입 (깃 유출 방지)
        manifestPlaceholders["NAVIGATION_API_KEY"] = NAV_KEY

        // (선택) 코드에서도 쓰고 싶으면:
        buildConfigField("String", "NAVIGATION_API_KEY", "\"$NAV_KEY\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("com.google.android.libraries.navigation:navigation:6.0.0")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation("androidx.fragment:fragment-ktx:1.8.3") // commit{} 등
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

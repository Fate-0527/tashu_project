import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// 🔑 local.properties / 환경변수에서 API 키 읽기
//  └ gradleLocalProperties는 providers 인자를 함께 넘겨야 함
val props = gradleLocalProperties(rootDir, providers)
val M_KEY: String = props.getProperty("MAP_KEY")
    ?: System.getenv("MAP_KEY")
    ?: ""

android {
    namespace = "com.example.tashu_map"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.tashu_map"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // 🔽 Manifest에 치환 주입 (깃 유출 방지)
        manifestPlaceholders["MAP_KEY"] = M_KEY

        // (선택) 코드에서도 쓰고 싶으면:
        buildConfigField("String", "MAP_KEY", "\"$M_KEY\"")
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Google Maps Compose
    implementation("com.google.maps.android:maps-compose:6.8.0")

    // Compose with BOM (버전은 BOM이 관리)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.appcompat:appcompat:1.7.0")

    // AndroidX core/lifecycle
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Test/Debug
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

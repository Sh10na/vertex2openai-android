plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}

android {
    namespace = "com.vertex2openai"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.vertex2openai"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        ndk {
            // arm64 only: keeps the APK small; covers virtually all modern phones
            abiFilters += listOf("arm64-v8a")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

chaquopy {
    defaultConfig {
        version = "3.13"
        pip {
            // pydantic-core has no official Android wheel on PyPI; Flet publishes
            // cp313 android_24_arm64_v8a builds which work under Chaquopy.
            options("--only-binary", ":all:")
            options("--extra-index-url", "https://pypi.flet.dev/")

            install("pydantic==2.13.4")
            install("pydantic-settings>=2.2.1")
            install("fastapi>=0.110.0")
            install("uvicorn>=0.27.1")
            install("httpx[socks]>=0.25.0")
            install("google-genai>=2.30.1,<3")
            install("Pillow>=10.0.0")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "com.example.client_app_20"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.farm2store.client"
        minSdk = 23
        targetSdk = 34

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] =
                    "$projectDir/schemas"
            }
        }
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
            isShrinkResources = false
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
        viewBinding = true
    }
}

dependencies {

    /* =========================
       Core AndroidX
       ========================= */
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)

    /* =========================
       Material
       ========================= */
    implementation("com.google.android.material:material:1.12.0")

    /* =========================
       Navigation
       ========================= */
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)

    /* =========================
       Room DB
       ========================= */
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    /* =========================
       Lifecycle
       ========================= */
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)

    /* =========================
       Networking
       ========================= */
    implementation("com.android.volley:volley:1.2.1")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    /* =========================
       Image Loading (REQUIRED)
       ========================= */
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    /* =========================
       UI Utilities
       ========================= */
    implementation(libs.gson)
    implementation(libs.circleimageview)
    implementation("com.ncorti:slidetoact:0.9.0")

    /* =========================
       Socket.IO
       ========================= */
    implementation("io.socket:socket.io-client:2.0.1") {
        exclude(group = "org.json", module = "json")
    }

    /* =========================
       Testing
       ========================= */
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation("com.razorpay:checkout:1.6.33")
}

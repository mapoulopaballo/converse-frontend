plugins {
    alias(libs.plugins.android.application)
}

android {

    namespace = "com.example.myapplication"
    compileSdk = 35
    buildToolsVersion = "36.1.0"

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        prefab = true
        viewBinding = false
        dataBinding = false
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL.1}"
            excludes += "/commonMain/default/manifest"
            excludes += "/linuxMain/default/manifest"
            pickFirst("**/*.kotlin_builtins")
            pickFirst("**/*.kotlin_metadata")
            pickFirst("kotlin/reflect/reflect.kotlin_builtins")
            pickFirst("kotlin/coroutines/coroutines.kotlin_builtins")
            pickFirst("kotlin/internal/internal.kotlin_builtins")
        }
    }
    androidResources {
        noCompress.add("gstring")
        noCompress.add("**/gshmm")
        noCompress.add("**/gconf")
        noCompress.add("**/am")
        noCompress.add("**/graph")
        noCompress.add("**/ivector")
        noCompress.add("zip")
    }
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {
    implementation(libs.vosk.android)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.gson)
    implementation(libs.cardview)
    implementation(libs.constraintlayout)
    implementation(libs.core)
    implementation(libs.lifecycle.common)
    implementation(libs.annotation)
    implementation(libs.collection)
    implementation(libs.tracing)
    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

configurations.all {
    exclude(group = "org.glassfish.jaxb" , module = "jaxb-runtime")
    exclude(group = "jakarta.xml.bind" , module = "jakarta.xml.bind-api")
    exclude(group = "com.sun.istack" , module = "istack-commons-runtime")
    exclude(group = "org.jvnet.staxex" , module = "stax-ex")
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.2.10")

        failOnVersionConflict()
        preferProjectModules()
    }
}








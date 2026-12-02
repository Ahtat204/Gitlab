@file:OptIn(ApolloExperimental::class)

import com.apollographql.apollo.annotations.ApolloExperimental
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    alias(libs.plugins.apollo)
    alias(libs.plugins.kapt)
    alias(libs.plugins.hilt)
    alias(libs.plugins.secrets.gradle)
}
val localProps = Properties().apply {
    load(File(rootProject.projectDir, "local.properties").inputStream())
}
val treesitterDir = localProps.getProperty("treesitter.dir")
android {
    namespace = "com.ahtat204.gitlab"
    compileSdk = 35

    defaultConfig {
        manifestPlaceholders += mapOf()
        applicationId = "com.ahtat204.gitlab"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        manifestPlaceholders.putIfAbsent("appAuthRedirectScheme", "com.ahtat204.gitlab   ")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault())
        val formattedDate = dateFormat.format(Date())
        val fileName = "${rootProject.name}_v${versionName}_${versionCode}_${formattedDate}"
        setProperty("archivesBaseName", rootProject.name)
        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
        externalNativeBuild {
            cmake {
                cppFlags += ""
                arguments += "-DTREESITTER_DIR=$treesitterDir"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
        }
        debug {}
    }
    secrets {
        propertiesFileName = "secrets.properties"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

apollo {
    service("gitlab") {
        packageName.set("com.ahtat204.gitlab.data.queries")
        introspection {
            endpointUrl.set("https://gitlab.com/api/graphql")
            schemaFile.set(file("src/main/graphql/com/ahtat204/schema.graphqls"))
            addTypename.set("always")
            generateDataBuilders.set(true)
        }
        plugin("com.apollographql.cache:normalized-cache-apollo-compiler-plugin:1.0.4")
        pluginArgument("com.apollographql.cache.packageName", packageName.get())
    }
}
dependencies {
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.mockito.core)
    testImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.apollo.runtime)
    implementation(libs.retrofit)
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.androidx.material3.android)
    implementation(libs.appauth)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.material)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.apollo.normalized.cache)
    implementation(libs.apollo.http.cache)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.hilt.navigation.compose)
    testImplementation(libs.apollo.mockserver)
    testImplementation(libs.apollo.testing.support)
    testImplementation(libs.mockwebserver)
    androidTestImplementation(libs.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
}
configurations.all {
    resolutionStrategy {
        // Force resolution to OkHttp 4.x
        force("com.squareup.okhttp3:okhttp:4.12.0") // or the version you are using...
    }
    exclude(
        group = "com.squareup.okhttp3",
        module = "okhttp-coroutines"
    ) // Exclude okhttp-coroutines dependency, introduced in 5.0.0-alpha.X
}

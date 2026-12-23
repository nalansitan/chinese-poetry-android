import com.android.build.gradle.internal.api.ApkVariantOutputImpl
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

val baseUrl = providers.gradleProperty("POETRY_BASE_URL")
    .orElse(localProperties.getProperty("BASE_URL", "https://example.com/"))

// 可直接指向对象存储的不可变版本文件；留空时兼容自建 API。
val databaseUrl = providers.gradleProperty("POETRY_DATABASE_URL")
    .orElse(localProperties.getProperty("DATABASE_URL", ""))
val databaseSha256 = providers.gradleProperty("POETRY_DATABASE_SHA256")
    .orElse(localProperties.getProperty("DATABASE_SHA256", ""))

val databaseVersion = providers.gradleProperty("POETRY_DATABASE_VERSION")
    .orElse(localProperties.getProperty("DATABASE_VERSION", "2026110701"))
require(databaseVersion.get().toLongOrNull()?.let { it > 0 } == true) {
    "POETRY_DATABASE_VERSION must be a positive integer"
}

fun buildConfigString(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

require(databaseUrl.get().isEmpty() || (
    databaseUrl.get().startsWith("https://") && !databaseUrl.get().any { it.isWhitespace() }
)) { "POETRY_DATABASE_URL must be a public HTTPS URL" }
require(databaseUrl.get().isEmpty() || databaseSha256.get().matches(Regex("[a-fA-F0-9]{64}"))) {
    "POETRY_DATABASE_SHA256 must contain the database file SHA-256 when using object storage"
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(keystorePropertiesFile.inputStream())
    }
}

android {
    sourceSets["main"].assets.srcDir("../server/editions")
    namespace = "com.nalansitan.chinesepoetry"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nalansitan.chinesepoetry"
        minSdk = 24
        targetSdk = 34
        // major * 10000 + minor * 100 + patch；Release 工作流会强制校验。
        versionCode = 10500
        versionName = "1.5"

        buildConfigField("long", "DATABASE_VERSION", "${databaseVersion.get()}L")
        buildConfigField("String", "DATABASE_URL", buildConfigString(databaseUrl.get()))
        buildConfigField("String", "DATABASE_SHA256", buildConfigString(databaseSha256.get()))

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("STORE_FILE"))
                storePassword = keystoreProperties.getProperty("STORE_PASSWORD")
                keyAlias = keystoreProperties.getProperty("KEY_ALIAS")
                keyPassword = keystoreProperties.getProperty("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"${baseUrl.get()}\"")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
            buildConfigField("String", "BASE_URL", "\"${baseUrl.get()}\"")
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // AndroidX Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose BOM
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")

    // Room
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    implementation("androidx.room:room-paging:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.50")
    ksp("com.google.dagger:hilt-compiler:2.50")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // Paging
    val pagingVersion = "3.2.1"
    implementation("androidx.paging:paging-runtime-ktx:$pagingVersion")
    implementation("androidx.paging:paging-compose:$pagingVersion")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Retrofit & Network
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // WorkManager
    val workVersion = "2.9.0"
    implementation("androidx.work:work-runtime-ktx:$workVersion")

    // JSON Parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.xerial:sqlite-jdbc:3.41.2.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

android.applicationVariants.all {
    if (buildType.name == "release") {
        outputs.all {
            val output = this as ApkVariantOutputImpl
            output.outputFileName = "${rootProject.name}-v${versionName}-release.apk"
        }
    }
}

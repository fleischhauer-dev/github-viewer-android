plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")

    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")

    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")

    id("org.jetbrains.kotlin.plugin.compose")

    id("maven-publish")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties =
    if (keystorePropertiesFile.isValid()) {
        keystorePropertiesFile.getKeyValues()
    } else {
        emptyMap()
    }

android {
    namespace = "de.fhe.wla_app"
    compileSdk = 34

    if (keystorePropertiesFile.isValid()) {
        signingConfigs {
            create("release") {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
            }
        }
    }

    defaultConfig {
        applicationId = "de.fhe.wla_app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunner = "de.fhe.wla_app.CustomTestRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    flavorDimensions += "paidMode"
    productFlavors {
        create("free") {
            dimension = "paidMode"
            applicationIdSuffix = ".free"
            versionNameSuffix = "-free"
        }
        create("paid") {
            dimension = "paidMode"
            applicationIdSuffix = ".paid"
            versionNameSuffix = "-paid"
            secrets {
                propertiesFileName = "paid.secrets.properties"

                defaultPropertiesFileName = "paid.secrets.properties.example"

                ignoreList.add("keyToIgnore") // Ignore the key "keyToIgnore"
                ignoreList.add("sdk.*")       // Ignore all keys matching the regexp "sdk.*"
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.4.3"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    secrets {
        propertiesFileName = "secrets.properties"
        defaultPropertiesFileName = "secrets.properties.example"

        ignoreList.add("keyToIgnore") // Ignore the key "keyToIgnore",
        ignoreList.add("sdk.*")       // Ignore all keys matching the regexp "sdk.*"
    }
    kapt {
        correctErrorTypes = true
    }
}

dependencies {
    val coroutinesVersion = "1.6.1" // 1.3.9 before
    val coilVersion = "2.2.2"
    val coilDebugVersion = "3.0.0-rc01"
    val lifecycleViewModelComposeVersion = "2.6.2"
    val retrofitVersion = "2.9.0"
    val moshiVersion = "1.14.0"
    val okHttpVersion = "4.11.0"
    val navVersion = "2.8.2"
    val hiltVersion = "2.48"
    val androidxHiltVersion = "1.0.0"
    val dataStoreVersion = "1.1.1"
    val appAuthVersion = "0.11.1"
    val composeMaterialVersion = "1.7.3"
    val animationComposeVersion = "1.7.0-alpha07"
    val mockKVersion = "1.13.5"
    val roboelectricVersion = "4.10"
    val materialIconsExtendedVersion = "1.7.5"
    val appcompatVersion = "1.7.0"
    val profileInstallerVersion = "1.4.1"
    val coreKtxVersion = "1.9.0"
    val lifecycleRuntimeKtxVersion = "2.8.6"
    val activityComposeVersion = "1.8.1"
    val composeBomVersion = "2023.06.01"
    val material3Version = "1.3.1"
    val junitVersion = "4.13.2"
    val testExtJunitVersion = "1.2.1"
    val espressoCoreVersion = "3.6.1"

    // coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutinesVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutinesVersion")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$coroutinesVersion")

    // coil
    implementation("io.coil-kt:coil-compose:$coilVersion")
    debugImplementation("io.coil-kt.coil3:coil-test:$coilDebugVersion")

    // Lifecycle-ViewModel-Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleViewModelComposeVersion")

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")

    // Moshi
    implementation("com.squareup.moshi:moshi:$moshiVersion")
    implementation("com.squareup.moshi:moshi-kotlin:$moshiVersion")
    implementation("com.squareup.retrofit2:converter-moshi:$retrofitVersion")

    // OkHttp (optional but recommended for logging)
    implementation("com.squareup.okhttp3:logging-interceptor:$okHttpVersion")
    // mockwebserver
    testImplementation("com.squareup.okhttp3:mockwebserver:$okHttpVersion")

    // hilt
    implementation("com.google.dagger:hilt-android:$hiltVersion")
    kapt("com.google.dagger:hilt-android-compiler:$hiltVersion")
    kapt("androidx.hilt:hilt-compiler:$androidxHiltVersion")
    implementation("androidx.hilt:hilt-navigation-compose:$androidxHiltVersion")

    // hilt testing
    // for Robolectric tests
    testImplementation("com.google.dagger:hilt-android-testing:$hiltVersion")
    kaptTest("com.google.dagger:hilt-android-compiler:$hiltVersion")
    // for instrumented tests
    androidTestImplementation("com.google.dagger:hilt-android-testing:$hiltVersion")
    kaptAndroidTest("com.google.dagger:hilt-android-compiler:$hiltVersion")

    // datastore
    implementation("androidx.datastore:datastore-preferences:$dataStoreVersion")

    // Compose Material
    implementation("androidx.compose.material:material:$composeMaterialVersion")

    // mockk
    testImplementation("io.mockk:mockk:$mockKVersion")
    testImplementation("io.mockk:mockk-agent:${mockKVersion}")
    testImplementation("org.robolectric:robolectric:$roboelectricVersion")

    // extended default icons
    implementation("androidx.compose.material:material-icons-extended:$materialIconsExtendedVersion")

    // profileInstaller
    implementation("androidx.profileinstaller:profileinstaller:$profileInstallerVersion")

    // flavor dependent
    // free
    "freeImplementation"("androidx.appcompat:appcompat:$appcompatVersion")
    // paid
    // navigation
    "paidImplementation"("androidx.navigation:navigation-compose:$navVersion")
    androidTestImplementation("androidx.navigation:navigation-testing:$navVersion")
    // AppAuth
    "paidImplementation"("net.openid:appauth:$appAuthVersion")
    // shared element transition
    "paidImplementation"("androidx.compose.animation:animation:$animationComposeVersion")

    // default
    implementation("androidx.core:core-ktx:$coreKtxVersion")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleRuntimeKtxVersion")
    implementation("androidx.activity:activity-compose:$activityComposeVersion")
    implementation(platform("androidx.compose:compose-bom:$composeBomVersion"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:$material3Version")
    testImplementation("junit:junit:$junitVersion")
    androidTestImplementation("androidx.test.ext:junit:$testExtJunitVersion")
    androidTestImplementation("androidx.test.espresso:espresso-core:$espressoCoreVersion")
    androidTestImplementation(platform("androidx.compose:compose-bom:$composeBomVersion"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.register("printVersionName") {
    doLast {
        println("v" + android.defaultConfig.versionName + "." + android.defaultConfig.versionCode)
    }
}

tasks.named("publish") {
    dependsOn("assemble")
}

fun File.getKeyValues(): HashMap<String, String> {
    val items = HashMap<String, String>()
    this.forEachLine { line ->
        items[line.split("=")[0]] = line.split("=")[1]
    }
    return items
}

fun File.isValid(): Boolean {
    return this.exists() && this.readText().isNotBlank()
}

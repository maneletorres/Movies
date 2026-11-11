plugins {
    id("com.android.library")
}

android {
    namespace = "com.manishsputnikcorporation.movies.common_test"
    compileSdk = 37

    defaultConfig {
        minSdk = 30
        testOptions.targetSdk = 37
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":app"))
}
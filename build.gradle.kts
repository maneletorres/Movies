// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.dagger.hilt) apply false
    alias(libs.plugins.gradle.versions)
    alias(libs.plugins.version.catalog.update)
}

buildscript {
    dependencies {
        classpath(libs.androidx.room.gradle.plugin)
        classpath(libs.kotlin.gradle.plugin) // TODO: hace falta mantener para mantner la coherencia entre dependencias
    }
}

// region Gradle versions plugin configuration:
versionCatalogUpdate {
    sortByKey = false
}
// endregion
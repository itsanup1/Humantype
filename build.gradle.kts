// Top-level build file. Plugins are declared here (not applied) so that every
// module shares a single version, defined in gradle/libs.versions.toml.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

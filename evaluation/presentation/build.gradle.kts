plugins {
    alias(libs.plugins.mtcquiz.android.feature.ui)
    alias(libs.plugins.mtcquiz.android.hilt)
}

android {
    namespace = "com.gondroid.evaluation.presentation"
}

dependencies {

    // Librerias Android y compose
    implementation(libs.timber)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.text.google.fonts)

    // Image
    implementation(libs.coil.compose)

    // Lotiee

    implementation(projects.evaluation.domain)
    implementation(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.core.presentation.designsystem)

    // In-App Review
    implementation(libs.play.review.ktx)
}

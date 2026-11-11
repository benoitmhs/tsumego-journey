plugins {
    id("config-kmp-library")
    id("setup-koin")
    alias(libs.plugins.kotest)
    alias(libs.plugins.ksp)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Log
            implementation(libs.kermit)

            implementation(projects.kmp.repository)
            implementation(projects.kmp.core)
            implementation(projects.kmp.data)
        }
        commonTest.dependencies {
            // Unit test
            implementation(libs.kotest.engine)
            implementation(libs.kotest.assertions)
        }
        androidUnitTest.dependencies {
            implementation(libs.kotest.junit.runner)
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

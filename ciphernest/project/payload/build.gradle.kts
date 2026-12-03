plugins {
    id("com.android.application")
}

// The payload is never installed. Its classes.dex is pulled out of the built APK,
// encrypted, and shipped inside the main app as an asset (see build.sh).
android {
    namespace = "io.relab.ciphernest.payload"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "io.relab.ciphernest.payload"
        minSdk = 26
        targetSdk = 36
    }

    buildTypes {
        release {
            optimization {
                enable = true
                keepRules {
                    files.add(project.file("keep.pro"))
                }
            }
        }
    }

    sourceSets {
        getByName("main") {
            kotlin.directories.add(rootProject.file(".secrets/gen/payload").path)
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}

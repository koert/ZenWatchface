plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "nl.zencode.zenwatchface"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "nl.zencode.zenwatchface"
        minSdk = 34
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

    }

    buildTypes {
        // Watch Face Format packages are resource-only: minify drops the generated
        // code, but resource shrinking must stay off because nothing in code
        // references watchface.xml and it would be stripped.
        debug {
            isMinifyEnabled = true
            isShrinkResources = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = false
        }
    }
    enableKotlin = false
}

dependencies {
}
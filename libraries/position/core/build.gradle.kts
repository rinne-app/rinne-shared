import com.rinne.shared.extensions.rinneAndroid

plugins {
    alias(sharedLibs.plugins.rinne.multiplatform.library)
}

// Keys of a manual order, shared by the client and the server: pure Kotlin, every target.
kotlin {
    rinneAndroid("com.rinne.libraries.position.core")
    sourceSets.commonTest.dependencies {
        implementation(kotlin("test"))
    }
}

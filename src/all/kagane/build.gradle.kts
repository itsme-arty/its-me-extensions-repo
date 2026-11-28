import io.github.keiyoushi.gradle.api.ContentWarning

plugins {
    alias(kei.plugins.extension)
}

keiyoushi {
    name = "Kagane"
    versionCode = 34
    contentWarning = ContentWarning.MIXED
    libVersion = "1.6"

    listOf("en", "ja", "ko", "zh", "es", "es-419", "fr", "de", "pt", "pt-BR", "ru", "it", "id", "vi", "th", "pl", "hi", "ar").forEach {
        source {
            lang = it
            baseUrl = "https://kagane.org"
        }
    }

    deeplink {
        path("/series/..*")
    }
}

android {
    sourceSets {
        named("test") {
            kotlin.directories.add("test")
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation(libs.bundles.common)
    testImplementation(libs.tachiyomi.lib.v16)
    testImplementation(libs.junit)
}

// The @Source processor only applies to the extension itself, not to its unit tests
tasks.matching { it.name.startsWith("ksp") && it.name.endsWith("UnitTestKotlin") }.configureEach {
    enabled = false
}

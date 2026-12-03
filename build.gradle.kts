plugins {
    kotlin("jvm") version "2.3.0"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.2.1"
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
plugins {
    java
    application
    checkstyle
    id("com.diffplug.spotless") version "8.2.1"
}

group = "org.mensa"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.squareup.moshi:moshi:1.15.2")

    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "org.mensa.Main"
}

checkstyle {
    toolVersion = "13.1.0"
    maxWarnings = 0
    maxErrors = 0
}

spotless {
    java {
        googleJavaFormat()
        formatAnnotations()
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

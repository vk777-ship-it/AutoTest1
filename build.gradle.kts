plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Исправленный адрес с новой версией
    implementation("org.seleniumhq.selenium:selenium-java:4.45.0")
}

tasks.test {
    useJUnitPlatform()
}
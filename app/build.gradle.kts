plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25) // Change to 21 if you have JDK 21 installed
    }
}

javafx {
    version = "25" // Change to "21" if you switch the toolchain above to 21
    modules("javafx.controls", "javafx.fxml")
}

application {
    mainClass = "interpreter.Main" // Keep "interpreter.Main" if your entry point is there instead
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
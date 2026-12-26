plugins {
    java
    id("org.springframework.boot") version "4.1.2"
}

group = "org.example"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.1.2"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
}

springBoot {
    mainClass.set("org.example.tictactoe.TicTacToeApplication")
}

tasks.register<JavaExec>("runConsole") {
    group = "application"
    description = "Run the terminal TicTacToe client"
    dependsOn(tasks.named("classes"))
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("org.example.tictactoe.console.TicTacToeConsole")
    standardInput = System.`in`
}

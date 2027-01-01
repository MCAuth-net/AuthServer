plugins {
    id("java")
    id("application")
    id("com.gradleup.shadow") version "9.0.0"
}

application {
    mainClass.set("net.mcauth.AuthServer.Main")
}

group = "net.mcauth"
version = "1.0"

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.viaversion.com")
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    implementation("net.minestom:minestom:2026.09.12-26.2")
    implementation("com.viaversion:viaminestom:1.0.0-SNAPSHOT")
    implementation("dev.hollowcube:schem:2.0.1")
    implementation("ch.qos.logback:logback-classic:1.6.10")
    implementation("it.unimi.dsi:fastutil:8.5.19")
    implementation("io.github.classgraph:classgraph:4.8.184")
    implementation("org.yaml:snakeyaml:2.3")
    implementation("net.kyori:adventure-text-minimessage:5.2.0")
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("io.lettuce:lettuce-core:8.0.0.BETA2")
    implementation("com.zaxxer:HikariCP:7.1.0")
    implementation("com.maxmind.geoip2:geoip2:5.0.0")
    implementation("com.ibm.icu:icu4j:79.1")
    implementation(platform("io.papermc.pearl:pearl-bom:0.0.2"))
    implementation("io.papermc.pearl:pearl-console-log4j")

    runtimeOnly("org.jline:jline-terminal-ffm:4.7.1")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.shadowJar {
    archiveFileName.set("AuthServer.jar")
    mergeServiceFiles()
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

tasks.test {
    useJUnitPlatform()
}
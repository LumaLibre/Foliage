import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("java")
    id("io.freefair.lombok") version "9.5.0"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("com.gradleup.shadow") version "9.4.2"
}

group = "dev.lumas.foliage"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.jsinco.dev/public")
    maven("https://repo.wyck.dev/public/")
    maven("https://eldonexus.de/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
    compileOnly("org.spongepowered:configurate-yaml:4.2.0")
    compileOnly("net.strokkur.commands:annotations-paper:2.1.4")
    annotationProcessor("net.strokkur.commands:processor-paper:2.1.4")
    implementation("dev.wyck:wyck-vanilla:4.0.0-0db056f")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}


tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.runServer {
    minecraftVersion("26.1.2")
}

tasks.shadowJar {
    relocate("dev.wyck", "dev.lumas.foliage.shaded.wyck")
}

val externalWyckJar by tasks.registering(ShadowJar::class) {
    group = "build"
    description = "Builds a jar that depends on the standalone Wyck plugin instead of bundling Wyck."
    archiveClassifier.set("external-wyck")
    from(sourceSets.main.get().output)
    configurations = listOf(project.configurations.runtimeClasspath.get())
    dependencies {
        exclude(dependency("dev.wyck:.*:.*"))
    }
    filesMatching("plugin.yml") {
        filter { line -> if (line.startsWith("softdepend:")) "depend:\n  - Wyck\n$line" else line }
    }
}

tasks.build {
    dependsOn(externalWyckJar)
}

plugins {
    java
    id("com.gradleup.shadow") version "8.3.6"
    id("com.github.gmazzo.buildconfig") version "4.1.2"
}

group = "dev.xcrafttm"
version = "1.0.1"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.okaeri.cloud/releases")
}

dependencies {
    compileOnly("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    compileOnly("org.apache.logging.log4j:log4j-core:2.24.1")

    implementation("eu.okaeri:okaeri-configs-yaml-snakeyaml:6.1.0-beta.4")
    implementation("dev.jorel:commandapi-velocity-shade:12.1.0")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.velocitypowered:velocity-api:3.4.0-SNAPSHOT")
    testImplementation("org.apache.logging.log4j:log4j-core:2.24.1")
}

buildConfig {
    packageName("dev.xcrafttm.xcvelocitytools")
    buildConfigField("String", "VERSION", "\"${project.version}\"")
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(17)
        options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation"))
    }

    test {
        useJUnitPlatform()
    }

    jar {
        archiveClassifier.set("thin")
    }

    shadowJar {
        archiveClassifier.set("")
        relocate("dev.jorel.commandapi", "dev.xcrafttm.xcvelocitytools.libs.commandapi")
        relocate("eu.okaeri", "dev.xcrafttm.xcvelocitytools.libs.okaeri")
        relocate("org.yaml.snakeyaml", "dev.xcrafttm.xcvelocitytools.libs.snakeyaml")
        exclude("META-INF/versions/*/module-info.class")
        exclude("META-INF/maven/**")
    }

    assemble {
        dependsOn(shadowJar)
    }
}

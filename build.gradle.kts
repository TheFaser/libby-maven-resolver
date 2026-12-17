import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("java")
    id("com.vanniktech.maven.publish") version "0.36.0"
    id("com.gradleup.shadow") version "9.3.1"
}

group = "com.alessiodp.libby.maven.resolver"
version = "1.1.0"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("org.jetbrains:annotations:24.1.0")
    implementation("org.apache.maven.resolver:maven-resolver-impl:1.9.18")
    implementation("org.apache.maven.resolver:maven-resolver-supplier:1.9.18")
    implementation("org.slf4j:slf4j-nop:1.7.36")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.withType<ShadowJar> {
    archiveClassifier.set("")
    minimize()
}

tasks.jar {
    finalizedBy("shadowJar")
}

mavenPublishing {
    publishToMavenCentral(true)
    coordinates("net.flectone", "libby-maven-resolver", "1.1.0")

    pom {
        name = "libby-maven-resolver"
        description = "Utility to download transitive dependencies for Libby"
        url = "https://github.com/AlessioDP/libby-maven-resolver"
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/license/mit/")
            }
        }

        developers {
            developer {
                id = "AlessioDP"
                email = "me@alessiodp.com"
            }
        }

        scm {
            connection = "scm:git:git://github.com/AlessioDP/libby-maven-resolver.git"
            developerConnection = "scm:git:git@github.com:AlessioDP/libby-maven-resolver.git"
            url = "https://github.com/AlessioDP/libby-maven-resolver"
        }
    }

    signAllPublications()
}
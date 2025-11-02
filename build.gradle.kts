plugins {
    id("java")
    id("me.champeau.jmh") version "0.7.2"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.instancio:instancio-core:2.16.0")
    implementation("io.reactivex.rxjava3:rxjava:3.1.8")
}
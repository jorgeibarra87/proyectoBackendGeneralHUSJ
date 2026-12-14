plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":core"))
    implementation(project(":traslados"))
    implementation(project(":talentohumano"))
    developmentOnly("org.springframework.boot:spring-boot-devtools")
}

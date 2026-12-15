plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":core"))
    implementation(project(":traslados_internos_urgencias"))
    implementation(project(":talentohumano"))
    developmentOnly("org.springframework.boot:spring-boot-devtools")
}

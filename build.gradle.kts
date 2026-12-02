import dev.slne.surf.api.gradle.util.registerRequired

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin") version "+"
}

group = "dev.slne.surf.spawn"
version = findProperty("version") as String

dependencies {
    compileOnly(libs.surf.core.api.paper)

    testImplementation(libs.surf.core.i18n)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

sourceSets.test {
    runtimeClasspath += sourceSets.main.get().compileClasspath
}

tasks.test {
    useJUnitPlatform()
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.spawn.PaperMain")
    foliaSupported(true)
    generateLibraryLoader(false)

    useCanvasMc()

    authors.addAll("red")

    serverDependencies {
        registerRequired("surf-core-paper")
    }
}

// Plugins are applied per module and versioned in gradle/libs.versions.toml.
tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

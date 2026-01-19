pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.architectury.dev")
        maven("https://files.minecraftforge.net/maven/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://jitpack.io")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.5"
}

// Load version-specific gradle.properties
fun loadVersionProperties(version: String) {
    val versionPropsFile = file("gradle.properties.$version")
    println("Loading properties from: ${versionPropsFile.absolutePath}")
    if (versionPropsFile.exists()) {
        println("File exists, loading properties...")
        versionPropsFile.useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
                val parts = line.split("=", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val value = parts[1].trim()
                    if (key.isNotEmpty()) {
                        ext[key] = value
                        println("Loaded property: $key = $value")
                    }
                }
            }
        }
    } else {
        println("File does not exist!")
    }
}

// Load project-specific gradle.properties (for platform detection)
fun loadProjectProperties(projectName: String) {
    val projectPropsFile = file("gradle.properties.$projectName")
    println("Loading project-specific properties from: ${projectPropsFile.absolutePath}")
    if (projectPropsFile.exists()) {
        println("Project file exists, loading properties...")
        projectPropsFile.useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
                val parts = line.split("=", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val value = parts[1].trim()
                    if (key.isNotEmpty()) {
                        ext[key] = value
                        println("Loaded project property: $key = $value")
                    }
                }
            }
        }
    } else {
        println("Project file does not exist: $projectName")
    }
}

stonecutter {
    centralScript = "build.gradle.kts"
    kotlinController = true
    shared {
        fun mc(loader: String, vararg versions: String) {
            for (version in versions) {
                val projectName = "$version-$loader"
                vers(projectName, version)
                loadVersionProperties(version)
                loadProjectProperties(projectName)  // Load project-specific platform settings
            }
        }
        mc("fabric", "1.20.1")
        mc("forge", "1.20.1")
        mc("fabric", "1.21.1")
        mc("neoforge", "1.21.1")
    }
    create(rootProject)
}

rootProject.name = "dungeonplay"
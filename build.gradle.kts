plugins {
    id("dev.architectury.loom") version "1.11-SNAPSHOT"
    id("architectury-plugin") version "3.4-SNAPSHOT"
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("me.modmuss50.mod-publish-plugin") version "0.5.1" apply false
}

// Set Loom platform BEFORE plugins are applied
val loader = project.name.substringAfterLast("-")
val minecraft = stonecutter.current.version

// Set platform property early so Loom can detect it
project.ext["loom.platform"] = when (loader) {
    "forge" -> "forge"
    "neoforge" -> "neoforge"
    else -> "fabric"
}

// Debug output
println("=== DEBUG: Project ${project.name} ===")
println("Detected loader: $loader")
println("Stonecutter version: $minecraft")
println("Loom platform: ${project.ext["loom.platform"]}")
println("================================")

version = "${project.property("mod.version")}+$minecraft"
group = project.property("mod.group") as String
base {
    archivesName.set("${project.property("mod.id")}-$loader")
}


// Note: In Stonecutter setup, we don't use architectury.common since each version is its own project
// architectury.common is only needed when using the traditional Architectury multi-project structure

repositories {
    mavenCentral()
    maven("https://files.minecraftforge.net/maven/")
    maven("https://maven.neoforged.net/releases/")
    maven("https://maven.fabricmc.net/")
    maven("https://maven.architectury.dev/")
    maven("https://maven.parchmentmc.org")
    maven("https://maven.shedaniel.me/")
    maven("https://api.modrinth.com/maven")
    maven("https://jitpack.io")
    maven("https://cursemaven.com")
}

// Function to load version-specific properties
fun getVersionProperty(key: String): String {
    // Always check version-specific file first for version-dependent properties
    val versionPropsFile = rootProject.file("gradle.properties.$minecraft")
    println("DEBUG [$minecraft/$loader]: Looking for $key in ${versionPropsFile.absolutePath}, exists: ${versionPropsFile.exists()}")

    if (versionPropsFile.exists()) {
        versionPropsFile.useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.forEach { line ->
                val parts = line.split("=", limit = 2)
                if (parts.size == 2) {
                    val propKey = parts[0].trim()
                    val propValue = parts[1].trim()
                    if (propKey == key && propValue.isNotEmpty()) {
                        println("DEBUG: Found $key = $propValue in gradle.properties.$minecraft")
                        return propValue
                    }
                }
            }
        }
    }

    // Fallback to project property
    val value = project.findProperty(key)?.toString()
    if (value != null && value != "[VERSIONED]") {
        println("DEBUG: Using project property for $key = $value")
        return value
    }

    // Fallback defaults (matching the gradle.properties files)
    val fallback = when (key) {
        "deps.fabric_loader" -> "0.17.2"
        "deps.fabric_version" -> if (minecraft == "1.20.1") "0.92.6+1.20.1" else "0.106.0+1.21.1"
        "deps.forge_loader" -> "47.4.10"
        "deps.neoforge_loader" -> "21.1.74"
        "deps.architectury_version" -> if (minecraft == "1.20.1") "9.2.14" else "13.0.5"
        "deps.yarn_build" -> if (minecraft == "1.20.1") "10" else "4"
        else -> ""
    }
    println("DEBUG: Using fallback for $key = $fallback")
    return fallback
}

dependencies {
    // Core Minecraft dependency
    minecraft("com.mojang:minecraft:$minecraft")
    
    // Use Parchment for 1.20.1, official Mojang mappings for 1.21.1
    if (minecraft == "1.20.1") {
        mappings(loom.layered {
            officialMojangMappings()
            parchment("org.parchmentmc.data:parchment-1.20.1:2023.09.03@zip")
        })
    } else {
        // Use official Mojang mappings for 1.21.1 (both Fabric and NeoForge)
        mappings(loom.officialMojangMappings())
    }
    
    // Platform-specific dependencies - use if statements instead of when to avoid compilation issues
    if (loader == "fabric") {
        modImplementation("net.fabricmc:fabric-loader:${getVersionProperty("deps.fabric_loader")}")
        modImplementation("net.fabricmc.fabric-api:fabric-api:${getVersionProperty("deps.fabric_version")}")
        modImplementation("dev.architectury:architectury-fabric:${getVersionProperty("deps.architectury_version")}")

        // Runtime dependencies for Fabric - only for 1.20.1 as these mods aren't updated for 1.21.1
        if (minecraft == "1.20.1") {
            modRuntimeOnly("maven.modrinth:serene-seasons:c1BdjabH") // Serene Seasons 9.1.0.2
            modRuntimeOnly("maven.modrinth:glitchcore:25HLOiOl") // GlitchCore 0.0.1.1
        }
        modRuntimeOnly("com.electronwill.night-config:core:3.6.6")
        modRuntimeOnly("com.electronwill.night-config:toml:3.6.6")
        modRuntimeOnly("net.jodah:typetools:0.6.3")
    }
    
    if (loader == "forge") {
        // Use the proper Forge dependency configuration
        "forge"("net.minecraftforge:forge:$minecraft-${getVersionProperty("deps.forge_loader")}")
        modImplementation("dev.architectury:architectury-forge:${getVersionProperty("deps.architectury_version")}")
    }
    
    if (loader == "neoforge") {
        val neoforgeVersion = getVersionProperty("deps.neoforge_loader")
        // Use string-based dependency configuration to avoid compilation issues
        // Note: NeoForge versions don't use the minecraft-version prefix
        dependencies.add("neoForge", "net.neoforged:neoforge:$neoforgeVersion")
        modImplementation("dev.architectury:architectury-neoforge:${getVersionProperty("deps.architectury_version")}")
    }
}

// Configure source directories and exclusions
sourceSets {
    main {
        java {
            // Only include shared root source directory
            // Version-specific directories cause duplication issues and import conflicts
            val sharedSrc = rootProject.file("src/main/java")
            if (sharedSrc.exists()) {
                srcDir(sharedSrc)
            }
            // Add version-specific common sources
            val versionedCommonSrc = rootProject.file("$minecraft/common/src/main/java")
            if (versionedCommonSrc.exists()) {
                srcDir(versionedCommonSrc)
            }

            // Exclude unused game modules to reduce complexity
            exclude("**/simonsays/**")

            // Exclude loader-specific implementations that don't match this loader
            if (loader == "fabric") {
                exclude("**/ForgeNetworkHandler.java")
                exclude("**/NeoForgeNetworkHandler.java")
                exclude("**/ForgePlatformHelper.java")
                exclude("**/DungeonPlayForge.java")
            } else if (loader == "forge") {
                exclude("**/FabricNetworkHandler.java")
                exclude("**/NeoForgeNetworkHandler.java")
                exclude("**/FabricPlatformHelper.java")
                exclude("**/DungeonPlayFabric.java")
            } else if (loader == "neoforge") {
                exclude("**/FabricNetworkHandler.java")
                exclude("**/ForgeNetworkHandler.java")
                exclude("**/FabricPlatformHelper.java")
                exclude("**/ForgePlatformHelper.java")
                exclude("**/DungeonPlayFabric.java")
                exclude("**/DungeonPlayForge.java")
            }
        }
        
        // Always include shared resources first, but exclude platform-specific metadata
        resources.srcDir(rootProject.file("src/main/resources"))

        // Add version-specific resources on top (these will override shared resources)
        if (minecraft == "1.21.1") {
            if (loader == "fabric") {
                resources.srcDir(rootProject.file("$minecraft/fabric/src/main/resources"))
            } else if (loader == "neoforge") {
                val neoforgeResources = rootProject.file("$minecraft/forge/src/main/resources")
                resources.srcDir(neoforgeResources)
                // Enable property substitution for version-specific resources
                tasks.named<ProcessResources>("processResources").configure {
                    filesMatching("META-INF/neoforge.mods.toml") {
                        expand("version" to project.version.toString())
                    }
                    // Exclude Fabric metadata from NeoForge build
                    exclude("fabric.mod.json")
                }
            }
        } else if (minecraft == "1.20.1") {
            if (loader == "fabric") {
                resources.srcDir(rootProject.file("$minecraft/fabric/src/main/resources"))
            } else if (loader == "forge") {
                val forgeResources = rootProject.file("$minecraft/forge/src/main/resources")
                resources.srcDir(forgeResources)
                // Enable property substitution for version-specific resources
                tasks.named<ProcessResources>("processResources").configure {
                    filesMatching("META-INF/mods.toml") {
                        expand("version" to project.version.toString())
                    }
                    // Exclude Fabric metadata from Forge build
                    exclude("fabric.mod.json")
                }
            }
        }
    }
}

// Note: META-INF is manually removed from build/resources/main for Forge development
// to prevent NeoForge from scanning the directory as a mod file

loom {
    // Note: DungeonPlay doesn't use access wideners currently
    // accessWidenerPath = rootProject.file("src/main/resources/dungeonplay.accesswidener")

    if (loader == "neoforge") {
        // NeoForge 1.21.1+
        neoForge {
            // Mixins go in META-INF/mods.toml for NeoForge
        }
    } else if (loader == "forge") {
        // Forge 1.20.1
        forge {
            // mixinConfig("dungeonplay-forge.mixins.json") // DungeonPlay doesn't use mixins currently
        }
    }
}

java {
    withSourcesJar()
    // Use Java 21 for 1.21.1, Java 17 for 1.20.1
    val javaVersion = if (minecraft == "1.21.1") JavaVersion.VERSION_21 else JavaVersion.VERSION_17
    targetCompatibility = javaVersion
    sourceCompatibility = javaVersion
}

// Set duplicates strategy for all copy tasks
tasks.withType<AbstractCopyTask> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

val shadowBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

tasks.shadowJar {
    configurations = listOf(shadowBundle)
    archiveClassifier = "dev-shadow"
}

tasks.remapJar {
    injectAccessWidener = false // Disabled to prevent namespace conflicts in universal JAR
    input = tasks.shadowJar.get().archiveFile
    archiveClassifier = null
    dependsOn(tasks.shadowJar)
}

tasks.jar {
    archiveClassifier = "dev"
}

val buildAndCollect = tasks.register<Copy>("buildAndCollect") {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
    from(tasks.remapJar.get().archiveFile, tasks.remapSourcesJar.get().archiveFile)
    into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}/$loader"))
    dependsOn("build")
}

if (stonecutter.current.isActive) {
    rootProject.tasks.register("buildActive") {
        group = "project"
        dependsOn(buildAndCollect)
    }

    rootProject.tasks.register("runActive") {
        group = "project"
        dependsOn(tasks.named("runClient"))
    }
}

tasks.processResources {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    filesMatching("fabric.mod.json") {
        expand(
            "id" to project.property("mod.id"),
            "name" to project.property("mod.name"),
            "version" to project.property("mod.version"),
            "description" to project.property("mod.description"),
            "minecraft" to project.property("mod.mc_dep_fabric")
        )
    }
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(
            "id" to project.property("mod.id"),
            "name" to project.property("mod.name"),
            "version" to project.property("mod.version"),
            "description" to project.property("mod.description"),
            "minecraft_version" to minecraft,
            "loader_version" to if (loader == "forge") getVersionProperty("deps.forge_loader") else getVersionProperty("deps.neoforge_loader"),
            "architectury_version" to getVersionProperty("deps.architectury_version"),
            "author" to "Netroaki"
        )
    }
}

tasks.build {
    group = "versioned"
    description = "Must run through 'chiseledBuild'"
}

// Debug task to check platform detection
tasks.register("printPlatformInfo") {
    doLast {
        println("=== Platform Debug Info ===")
        println("Minecraft: $minecraft")
        println("Loader: $loader")
        println("Loom platform: ${loom.platform.get().name}")
        println("========================")
    }
}
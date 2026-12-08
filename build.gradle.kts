import com.diffplug.spotless.LineEnding

plugins {
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
    id("com.diffplug.spotless") version "8.9.0"
    `maven-publish`
}

fun prop(name: String): String = providers.gradleProperty(name).get()

group = prop("mod_group_id")
version = "${prop("mod_version")}+${prop("minecraft_version")}-fabric"
base { archivesName = prop("mod_id") }

repositories {
    maven("https://maven.blamejared.com/") { name = "BlameJared" }
    maven("https://api.modrinth.com/maven") {
        name = "Modrinth"
        content { includeGroup("maven.modrinth") }
    }
    mavenCentral()
}

// Integrations whose mods have no Fabric 26.3 build are excluded from compilation.
val excludedSources = listOf(
    "com/leclowndu93150/thaumaturge/compat/dynamictrees/**",
    "com/leclowndu93150/thaumaturge/compat/apothicenchanting/**",
    "com/leclowndu93150/thaumaturge/compat/ftblibrary/**",
)

sourceSets {
    main {
        java { excludedSources.forEach { exclude(it) } }
    }
}

loom {
    mods {
        register(prop("mod_id")) { sourceSet(sourceSets.main.get()) }
    }
    runs {
        named("client") { runDir("run") }
        named("server") { runDir("run"); programArg("--nogui") }
    }
}

// Generated resources (models, lang, recipes, loot, tags, worldgen, data maps, ...) are produced by `runDatagen`
// into src/generated/resources (gitignored) and added to the main resources.
fabricApi {
    configureDataGeneration {
        client = true
        modId = prop("mod_id")
        outputDirectory = file("src/generated/resources")
        addToResources = true
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${prop("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")

    // NeoForge-style TOML configs (ModConfigSpec) are backed by NightConfig, shipped jar-in-jar.
    implementation("com.electronwill.night-config:core:${prop("night_config_version")}")
    implementation("com.electronwill.night-config:toml:${prop("night_config_version")}")
    include("com.electronwill.night-config:core:${prop("night_config_version")}")
    include("com.electronwill.night-config:toml:${prop("night_config_version")}")

    compileOnly("mezz.jei:jei-${prop("minecraft_version")}-common-api:${prop("jei_version")}")
    compileOnly("mezz.jei:jei-${prop("minecraft_version")}-fabric-api:${prop("jei_version")}")
    compileOnly("mezz.jei:jei-${prop("minecraft_version")}-fabric:${prop("jei_version")}")
    runtimeOnly("mezz.jei:jei-${prop("minecraft_version")}-fabric:${prop("jei_version")}")
    compileOnly("net.mezzdev.config:mezz_config-${prop("minecraft_version")}-fabric:0.7.1")

    compileOnly("maven.modrinth:jade:${prop("jade_version")}")
    runtimeOnly("maven.modrinth:jade:${prop("jade_version")}")
    runtimeOnly("maven.modrinth:lithostitched:${prop("lithostitched_version")}")
    compileOnly("maven.modrinth:iris:${prop("iris_version")}")
    compileOnly("maven.modrinth:distanthorizons:${prop("distant_horizons_version")}")
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version,
        "mod_id" to prop("mod_id"),
        "mod_name" to prop("mod_name"),
        "description" to prop("mod_description"),
        "license" to prop("mod_license"),
        "minecraft_version_range" to prop("minecraft_version_range"),
        "loader_version" to prop("loader_version"),
    )
    inputs.properties(props)
    // Plain token replacement (not Groovy templates): fabric.mod.json contains '$' in injected class names.
    filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) {
        filter { line -> props.entries.fold(line) { acc, (k, v) -> acc.replace("\${" + k + "}", v.toString()) } }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xmaxerrs")
    options.compilerArgs.add("100000")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}

tasks.jar {
    exclude("com/leclowndu93150/thaumaturge/debug/**")
    from("LICENSE") { rename { "${it}_${prop("mod_id")}" } }
}

tasks.named("test") { enabled = false }

spotless {
    lineEndings = LineEnding.UNIX
    java {
        target(fileTree("src") { include("**/*.java") })
        eclipse("4.26").configProperties(
            """
            org.eclipse.jdt.core.formatter.lineSplit=200
            org.eclipse.jdt.core.formatter.join_wrapped_lines=true
            org.eclipse.jdt.core.formatter.comment.format_javadoc_comments=false
            org.eclipse.jdt.core.formatter.comment.format_block_comments=false
            org.eclipse.jdt.core.formatter.comment.format_line_comments=false
            org.eclipse.jdt.core.formatter.keep_method_body_on_one_line=one_line_if_empty
            org.eclipse.jdt.core.formatter.keep_type_declaration_on_one_line=one_line_if_empty
            org.eclipse.jdt.core.formatter.alignment_for_parameters_in_constructor_declaration=0
            org.eclipse.jdt.core.formatter.alignment_for_parameters_in_method_declaration=0
            org.eclipse.jdt.core.formatter.tabulation.char=space
            org.eclipse.jdt.core.formatter.tabulation.size=4
            org.eclipse.jdt.core.formatter.indentation.size=4
            org.eclipse.jdt.core.formatter.continuation_indentation=2
            org.eclipse.jdt.core.formatter.number_of_empty_lines_to_preserve=1
            """.trimIndent()
        )
        trimTrailingWhitespace()
        endWithNewline()
    }
}

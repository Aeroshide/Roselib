plugins {
    id("dev.kikugie.loom-back-compat")
    id("maven-publish")
    id("com.modrinth.minotaur")
}

version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = property("mod.archives_name") as String

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

val testRunDir = rootProject.file("runs/test-${sc.current.version}")

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    mods {
        register("rose_bush") {
            sourceSet(sourceSets.main.get())
        }
        register("rose_bush_test") {
            sourceSet(sourceSets.test.get())
        }
    }

    runs {
        register("roseBushTest") {
            client()
            source(sourceSets.test.get())
            jvmArguments.add("-Drosebush.test.enabled=true")
            task {
                doFirst {
                    val configDir = testRunDir.resolve("config")
                    if (configDir.exists()) configDir.deleteRecursively()
                    testRunDir.mkdirs()
                    testRunDir.resolve("options.txt").writeText(
                        "onboardAccessibility:false\ntutorialStep:none\npauseOnLostFocus:false\n"
                    )
                }
            }
        }
    }

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = name != "roseBushTest"
        runDirectory = if (name == "roseBushTest") testRunDir else rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

repositories {
    mavenCentral()
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://maven.terraformersmc.com/releases/", "TerraformersMC", "com.terraformersmc", "io.github.prospector")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    val fabricApiVersion: String = sc.properties["deps.fabric_api"]
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

    val modMenuGroup: String = sc.properties["deps.modmenu_group"]
    val modMenuVersion: String = sc.properties["deps.modmenu"]
    modCompileOnly("$modMenuGroup:modmenu:$modMenuVersion") {
        isTransitive = false
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

if (sc.current.parsed < "1.19") {
    sourceSets.main {
        output.setResourcesDir(java.classesDirectory)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    processResources {
        fun MutableMap<String, String>.register(key: String, property: String) {
            val value: String = sc.properties[property]
            inputs.property(key, value)
            set(key, value)
        }

        val javaMajor = requiredJava.majorVersion
        val mixinJava = "JAVA_$javaMajor"
        val fabricApiDep = if (sc.current.parsed >= "1.19") "fabric-api" else "fabric"

        val modFullVersion = project.version.toString()

        val props = buildMap {
            register("id", "mod.id")
            register("name", "mod.name")
            put("version", modFullVersion)
            register("minecraft", "mod.mc_compat")
            put("java", javaMajor)
            put("mixinJava", mixinJava)
            put("fabricApiDep", fabricApiDep)
        }

        inputs.property("version", modFullVersion)
        inputs.property("java", javaMajor)
        inputs.property("mixinJava", mixinJava)
        inputs.property("fabricApiDep", fabricApiDep)

        filesMatching("fabric.mod.json") { expand(props) }
        filesMatching("*.mixins.json") {
            expand("java" to mixinJava)
        }
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        val archiveBase = project.property("mod.archives_name") as String
        from(rootProject.file("LICENSE")) {
            rename { "${it}_$archiveBase" }
        }
        from(rootProject.file("NOTICE")) {
            rename { "${it}_$archiveBase" }
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", project.property("mod.version"))
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            groupId = property("mod.group") as String
            artifactId = property("mod.archives_name") as String
            from(components["java"])
        }
    }
}

modrinth {
    token.set(providers.environmentVariable("MODRINTH_TOKEN").orElse(""))
    projectId.set("WpCaRM4Y")
    versionNumber.set(project.version.toString())
    versionName.set("${property("mod.name")} ${project.version}")
    versionType.set(providers.gradleProperty("modrinth.versionType").orElse("release"))
    file.set(loomx.modJar.flatMap { it.archiveFile })
    additionalFiles.add(loomx.modSourcesJar)
    gameVersions.addAll(compatibleVersions)
    loaders.add("fabric")
    environment.set("client_or_server_prefers_both")
    changelog.set(
        providers.environmentVariable("MODRINTH_CHANGELOG")
            .orElse(providers.gradleProperty("modrinth.changelog"))
            .orElse("")
    )
    dependencies {
        required.project("fabric-api")
    }
    debugMode.set(providers.gradleProperty("modrinth.debug").map { it.toBoolean() }.orElse(false))
}

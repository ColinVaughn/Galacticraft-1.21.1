import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

plugins {
    java
    id("dev.architectury.loom")
    id("architectury-plugin")
    id("com.gradleup.shadow")
}

val runJei = project.findProperty("jei")?.toString()?.toBoolean() ?: false
val runEmi = project.findProperty("emi")?.toString()?.toBoolean() ?: false
val runRei = project.findProperty("rei")?.toString()?.toBoolean() ?: (!runJei && !runEmi)
val runAstrocraft = project.findProperty("astrocraft")?.toString()?.toBoolean() ?: true
val localMachineLib = rootProject.file("../MachineLib/fabric/build/libs").listFiles()
    ?.filter { it.name.startsWith("MachineLib-fabric-") && it.extension == "jar" }
    ?.filterNot { it.name.contains("-sources") || it.name.contains("-javadoc") || it.name.contains("-shadow") }
    ?.maxByOrNull { it.lastModified() }
val localDynamicDimensionsRoot = rootProject.file(
    rootProject.findProperty("dynamicdimensions.local.path")?.toString() ?: "../DynamicDimensions"
)
val localDynamicDimensions = localDynamicDimensionsRoot.resolve("fabric/build/libs").listFiles()
    ?.filter { it.name.startsWith("dynamicdimensions-fabric-") && it.extension == "jar" }
    ?.filterNot { it.name.contains("-sources") || it.name.contains("-javadoc") }
    ?.maxByOrNull { it.lastModified() }
val localMachineLibVersion = localMachineLib?.name?.removePrefix("MachineLib-fabric-")?.removeSuffix(".jar")
val localDynamicDimensionsVersion = localDynamicDimensions?.name?.removePrefix("dynamicdimensions-fabric-")?.removeSuffix(".jar")

base {
    archivesName.set("${rootProject.property("mod.name")}-${project.name}")
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

sourceSets {
    main {
        resources {
            srcDir("src/main/generated")
            exclude(".cache/")
        }
    }
}

loom {
    silentMojangMappingsLicense()
    accessWidenerPath.set(file("src/main/resources/galacticraft.accesswidener"))
    mixin.add(sourceSets.main.get(), "galacticraft.refmap.json")
    mixin.add(sourceSets.test.get(), "galacticraft-test.refmap.json")
    // Gives the test source set its own mod* configurations (modTestCompileOnly for the GeckoLib dummy).
    createRemapConfigurations(sourceSets.test.get())

    runs {
        named("client") {
            name("Fabric Client")
            source(sourceSets.test.get())
            property("fabric-tag-conventions-v2.missingTagTranslationWarning", "VERBOSE")
            if (project.hasProperty("burrowerClientTest")) {
                runDir("build/burrower-client-test")
                property("galacticraft.burrower.client-test", "true")
            }
            if (project.hasProperty("spaceflightClientTest")) {
                runDir("build/spaceflight-client-test")
                property("galacticraft.spaceflight.client-test", "true")
                property("galacticraft.spaceflight.ready-delay", project.findProperty("spaceflightReadyDelay")?.toString() ?: "0")
                property("galacticraft.spaceflight.gallery", project.hasProperty("spaceflightGallery").toString())
                property("galacticraft.spaceflight.render-distance", project.findProperty("spaceflightRenderDistance")?.toString() ?: "12")
            }
            if (project.hasProperty("addonClientTest")) {
                runDir("build/addon-client-test")
                property("galacticraft.surface-sky.client-test", "true")
                property("galacticraft.addon.client-test", "true")
            }
            if (project.hasProperty("surfaceSkyClientTest")) {
                runDir("build/surface-sky-client-test")
                property("galacticraft.surface-sky.client-test", "true")
            }
            if (project.hasProperty("stationSkyClientTest")) {
                runDir("build/station-sky-client-test")
                property("galacticraft.station-sky.client-test", "true")
            }
            if (project.hasProperty("beltClientTest")) {
                runDir("build/belt-client-test")
                property("galacticraft.belt.client-test", "true")
            }
            if (project.hasProperty("exhaustClientTest")) {
                runDir("build/exhaust-client-test")
                property("galacticraft.exhaust.client-test", "true")
            }
            if (project.hasProperty("researchTooltipClientTest")) {
                runDir("build/research-tooltip-client-test")
                property("galacticraft.research-tooltip.client-test", "true")
            }
            if (project.hasProperty("rocketClientTest")) {
                runDir("build/rocket-client-test")
                property("galacticraft.rocket.client-test", "true")
            }
            if (project.hasProperty("cargoClientTest")) {
                runDir("build/cargo-client-test")
                property("galacticraft.cargo.client-test", "true")
            }
            if (project.hasProperty("waterMachinesClientTest")) {
                runDir("build/water-machines-client-test")
                property("galacticraft.water-machines.client-test", "true")
            }
            if (project.hasProperty("geothermalClientTest")) {
                runDir("build/geothermal-client-test")
                property("galacticraft.geothermal.client-test", "true")
            }
            if (project.hasProperty("jupiterClientTest")) {
                runDir("build/jupiter-client-test")
                property("galacticraft.jupiter.client-test", "true")
            }
            if (project.hasProperty("jupiterStructuresClientTest")) {
                runDir("build/jupiter-structures-client-test")
                property("galacticraft.jupiter-structures.client-test", "true")
                // -PshotFilter=rover captures only the shots whose names contain "rover"
                if (project.hasProperty("shotFilter")) property("galacticraft.client-test.only", project.property("shotFilter").toString())
            }
            if (project.hasProperty("telepadClientTest")) {
                runDir("build/telepad-client-test")
                property("galacticraft.telepad.client-test", "true")
            }
            if (project.hasProperty("planetIceClientTest")) {
                runDir("build/planet-ice-client-test")
                property("galacticraft.planet-ice.client-test", "true")
            }
            if (project.hasProperty("telescopeClientTest")) {
                runDir("build/telescope-client-test")
                property("galacticraft.telescope.client-test", "true")
            }
            if (project.hasProperty("mercuryClientTest")) {
                runDir("build/mercury-client-test")
                property("galacticraft.mercury.client-test", "true")
            }
            if (project.hasProperty("volcanoClientTest")) {
                runDir("build/volcano-client-test")
                property("galacticraft.volcano.client-test", "true")
            }
            if (project.hasProperty("dustStormClientTest")) {
                runDir("build/dust-storm-client-test")
                property("galacticraft.dust-storm.client-test", "true")
            }
            if (project.hasProperty("spaceGearClientTest")) {
                runDir("build/space-gear-client-test")
                property("galacticraft.space-gear.client-test", "true")
            }
            if (project.hasProperty("teamFlagClientTest")) {
                runDir("build/team-flag-client-test")
                property("galacticraft.team-flag.client-test", "true")
            }
            if (project.hasProperty("flagEditorClientTest")) {
                runDir("build/flag-editor-client-test")
                property("galacticraft.flag-editor.client-test", "true")
            }
            if (project.hasProperty("slimelingClientTest")) {
                runDir("build/slimeling-client-test")
                property("galacticraft.slimeling.client-test", "true")
            }
            // -PcompatClientTest=<mod> runs that integration's client check; pair it with -P<mod>Runtime.
            if (project.hasProperty("compatClientTest")) {
                val target = project.property("compatClientTest").toString()
                runDir("build/compat-client-test-$target")
                property("galacticraft.compat.client-test", target)
            }
            if (project.hasProperty("burrowerVisualTest")) {
                runDir("build/burrower-visual-test")
                property("galacticraft.burrower.visual-test", "true")
            }
            if (project.hasProperty("burrowerPetTest")) {
                runDir("build/burrower-pet-test")
                property("galacticraft.burrower.pet-test", "true")
            }
        }
        named("server") {
            name("Fabric Server")
            source(sourceSets.test.get())
            // -PcompatServerTest=<mod> runs that integration's server check; pair it with -P<mod>Runtime.
            if (project.hasProperty("compatServerTest")) {
                val target = project.property("compatServerTest").toString()
                runDir("build/compat-server-test-$target")
                property("galacticraft.compat.server-test", target)
                programArg("--nogui")
            }
        }
        register("datagen") {
            client()
            name("Fabric Data Generation")
            source(sourceSets.main.get())
            runDir("build/datagen")
            property("fabric-api.datagen")
            property("fabric-api.datagen.modid", rootProject.property("mod.id").toString())
            property("fabric-api.datagen.output-dir", file("src/main/generated").toString())
            property("fabric-api.datagen.strict-validation", "false")
        }
        register("gametest") {
            server()
            name("Fabric GameTest Server")
            source(sourceSets.test.get())
            runDir("build/gametest")
            property("fabric-api.gametest")
            property("fabric-api.gametest.report-file", layout.buildDirectory.file("junit.xml").get().asFile.toString())
        }
    }
}

architectury {
    platformSetupLoomIde()
    fabric()
}

val common: Configuration by configurations.creating
val shadowCommon: Configuration by configurations.creating

configurations["compileClasspath"].extendsFrom(common)
configurations["runtimeClasspath"].extendsFrom(common)
configurations["developmentFabric"].extendsFrom(common)
configurations["testCompileClasspath"].extendsFrom(common)
configurations["testRuntimeClasspath"].extendsFrom(common)
configurations["testRuntimeClasspath"].extendsFrom(configurations["architecturyTransformerRuntimeClasspath"])

repositories {
    maven {
        name = "bundled"
        url = uri(rootProject.file("libs/maven"))
        metadataSources { mavenPom(); artifact() }
        content { includeGroup("dev.galacticraft") }
    }
    mavenLocal()
    if (localMachineLib != null) {
        ivy {
            name = "localMachineLibFabric"
            url = uri(localMachineLib.parentFile)
            patternLayout { artifact("[artifact]-[revision].[ext]") }
            metadataSources { artifact() }
            content { includeModule("dev.galacticraft.local", "MachineLib-fabric") }
        }
    }
    if (localDynamicDimensions != null) {
        ivy {
            name = "localDynamicDimensionsFabric"
            url = uri(localDynamicDimensions.parentFile)
            patternLayout { artifact("[artifact]-[revision].[ext]") }
            metadataSources { artifact() }
            content { includeModule("dev.galacticraft.local", "dynamicdimensions-fabric") }
        }
    }
    maven("https://repo.terradevelopment.net/repository/maven-releases/") {
        content { includeGroup("dev.galacticraft") }
    }
    maven("https://mvn.devos.one/snapshots/") {
        content { includeGroup("io.github.fabricators_of_create.Porting-Lib") }
    }
    maven("https://maven.shedaniel.me/") {
        content {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
            includeGroup("dev.architectury")
        }
    }
    maven("https://maven.modmuss50.me/") { content { includeGroup("teamreborn") } }
    maven("https://maven.terraformersmc.com/releases/") {
        content {
            includeGroup("com.terraformersmc")
            includeGroup("dev.emi")
        }
    }
    maven("https://maven.bai.lol/") {
        content {
            includeGroup("mcp.mobius.waila")
            includeGroup("lol.bai")
        }
    }
    maven("https://maven.blamejared.com/") { content { includeGroup("mezz.jei") } }
    maven("https://maven.ryanliptak.com/") { content { includeGroup("squeek.appleskin") } }
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
    maven("https://maven.ladysnake.org/releases") { content { includeGroup("org.ladysnake.cardinal-components-api") } }
    maven("https://maven.squiddev.cc") { content { includeGroup("cc.tweaked") } }
    maven("https://jm.gserv.me/repository/maven-public/") { content { includeGroup("info.journeymap") } }
    maven("https://maven.ryanhcode.dev/releases") { content { includeGroup("dev.ryanhcode.sable-companion") } }
    maven("https://maven.maxhenkel.de/repository/public") { content { includeGroup("de.maxhenkel.voicechat") } }
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") { content { includeGroup("software.bernie.geckolib") } }
}

/**
 * Dev runs load mods from the classpath, where Fabric Loader skips the jars a mod nests. This pulls
 * them out of a dev-only runtime dependency so they can be added beside it.
 */
fun nestedJars(dependency: String, name: String): ConfigurableFileCollection {
    val jar = configurations.detachedConfiguration(dependencies.create(dependency)).apply { isTransitive = false }.singleFile
    val out = layout.buildDirectory.dir("devlibs-nested/$name").get().asFile
    copy {
        from(zipTree(jar)) { include("META-INF/jars/*.jar") }
        eachFile { path = name.let { this.name } }
        includeEmptyDirs = false
        into(out)
    }
    return files(out.listFiles().orEmpty().filter { it.extension == "jar" })
}

/**
 * Like [nestedJars], but for mods built with a newer Loom than this project's: every jar (the mod
 * and the ones it nests, filtered by [keep]) is rewritten without its Loom version guard and its
 * nested-jar list, so Loom 1.7 will remap it for a dev run. Dev-only; never ships.
 */
fun flattenedDevJars(dependency: String, name: String, keep: (String) -> Boolean = { true }): ConfigurableFileCollection {
    val out = layout.buildDirectory.dir("devlibs-flat/$name").get().asFile.apply { deleteRecursively(); mkdirs() }
    val root = configurations.detachedConfiguration(dependencies.create(dependency)).apply { isTransitive = false }.singleFile
    val written = mutableListOf<File>()
    fun rewrite(bytes: ByteArray, fileName: String) {
        val nested = mutableListOf<Pair<String, ByteArray>>()
        val target = out.resolve(fileName)
        ZipInputStream(bytes.inputStream()).use { input ->
            ZipOutputStream(target.outputStream()).use { output ->
                while (true) {
                    val entry = input.nextEntry ?: break
                    if (entry.isDirectory) continue
                    var data = input.readBytes()
                    if (entry.name.startsWith("META-INF/jars/") && entry.name.endsWith(".jar")) {
                        nested += entry.name.substringAfterLast('/') to data
                        continue
                    }
                    if (entry.name == "META-INF/MANIFEST.MF") {
                        data = String(data).lines().filterNot { it.startsWith("Fabric-Loom-Version") }.joinToString("\r\n").toByteArray()
                    }
                    if (entry.name == "fabric.mod.json") {
                        @Suppress("UNCHECKED_CAST")
                        val json = groovy.json.JsonSlurper().parseText(String(data)) as MutableMap<String, Any?>
                        json.remove("jars")
                        data = groovy.json.JsonOutput.toJson(json).toByteArray()
                    }
                    output.putNextEntry(ZipEntry(entry.name))
                    output.write(data)
                    output.closeEntry()
                }
            }
        }
        written += target
        nested.filter { keep(it.first) }.forEach { rewrite(it.second, it.first) }
    }
    rewrite(root.readBytes(), root.name)
    return files(written)
}

dependencies {
    minecraft("com.mojang:minecraft:${rootProject.property("minecraft.version")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${rootProject.property("loader.version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${rootProject.property("fabric.version")}")
    modImplementation("dev.architectury:architectury-fabric:${rootProject.property("architectury.version")}")
    val energyApi = "teamreborn:energy:${rootProject.property("energy.version")}"
    modImplementation(energyApi)
    include(energyApi)

    implementation("de.javagl:obj:${rootProject.property("obj.version")}")
    include("de.javagl:obj:${rootProject.property("obj.version")}")

    if (localDynamicDimensions != null) {
        val dynamicDimensions = "dev.galacticraft.local:dynamicdimensions-fabric:$localDynamicDimensionsVersion"
        modImplementation(dynamicDimensions)
        include(dynamicDimensions)
    } else {
        val dynamicDimensions = "dev.galacticraft:dynamicdimensions-fabric:${rootProject.property("dynamicdimensions.version")}"
        modImplementation(dynamicDimensions)
        include(dynamicDimensions)
    }
    if (localMachineLib != null) {
        val machineLib = "dev.galacticraft.local:MachineLib-fabric:$localMachineLibVersion"
        modImplementation(machineLib)
        include(machineLib)
    } else {
        val machineLib = "dev.galacticraft:MachineLib-fabric:${rootProject.property("machinelib.version")}"
        modImplementation(machineLib)
        include(machineLib)
    }
    modImplementation("lol.bai:badpackets:fabric-${rootProject.property("badpackets.version")}")

    modCompileOnly("com.terraformersmc:modmenu:${rootProject.property("modmenu.version")}")
    modCompileOnly("me.shedaniel.cloth:cloth-config-fabric:${rootProject.property("cloth.config.version")}")
    if (runAstrocraft) {
        modLocalRuntime("me.shedaniel.cloth:cloth-config-fabric:${rootProject.property("cloth.config.version")}")
        modLocalRuntime("maven.modrinth:astrocraft:${rootProject.property("astrocraft.version")}")
    }
    modCompileOnly("mcp.mobius.waila:wthit:fabric-${rootProject.property("wthit.version")}")
    modCompileOnly("squeek.appleskin:appleskin-fabric:${rootProject.property("appleskin.version")}")
    modCompileOnly("maven.modrinth:jade:${rootProject.property("jade.fabric.version")}")
    "modTestCompileOnly"("maven.modrinth:jade:${rootProject.property("jade.fabric.version")}")
    if (project.hasProperty("jadeRuntime")) modLocalRuntime("maven.modrinth:jade:${rootProject.property("jade.fabric.version")}")
    compileOnly("de.maxhenkel.voicechat:voicechat-api:${rootProject.property("voicechat.api.version")}")
    // The plugin test drives Galacticraft's plugin with Voice Chat's own (plain Java) event interfaces;
    // with Voice Chat itself in the run, its jar supplies them.
    testCompileOnly("de.maxhenkel.voicechat:voicechat-api:${rootProject.property("voicechat.api.version")}")
    if (!project.hasProperty("voicechatRuntime")) testRuntimeOnly("de.maxhenkel.voicechat:voicechat-api:${rootProject.property("voicechat.api.version")}")
    modCompileOnly("maven.modrinth:thermoo:${rootProject.property("thermoo.fabric.version")}")
    "modTestCompileOnly"("maven.modrinth:thermoo:${rootProject.property("thermoo.fabric.version")}")
    if (project.hasProperty("thermooRuntime")) {
        modLocalRuntime("maven.modrinth:thermoo:${rootProject.property("thermoo.fabric.version")}")
        // Loader skips a bundle's nested jars in dev, so take the modules Thermoo needs directly.
        modLocalRuntime("org.ladysnake.cardinal-components-api:cardinal-components-base:${rootProject.property("cca.version")}")
        modLocalRuntime("org.ladysnake.cardinal-components-api:cardinal-components-entity:${rootProject.property("cca.version")}")
    }
    compileOnly("cc.tweaked:cc-tweaked-1.21.1-common-api:${rootProject.property("cctweaked.version")}") { isTransitive = false }
    compileOnly("cc.tweaked:cc-tweaked-1.21.1-core-api:${rootProject.property("cctweaked.version")}") { isTransitive = false }
    "modTestCompileOnly"("cc.tweaked:cc-tweaked-1.21.1-fabric-api:${rootProject.property("cctweaked.version")}") { isTransitive = false }
    // The test resolves peripherals the way a computer does, which goes through CC internals.
    "modTestCompileOnly"("maven.modrinth:cc-tweaked:${rootProject.property("cctweaked.fabric.version")}")
    testCompileOnly("cc.tweaked:cc-tweaked-1.21.1-common-api:${rootProject.property("cctweaked.version")}") { isTransitive = false }
    testCompileOnly("cc.tweaked:cc-tweaked-1.21.1-core-api:${rootProject.property("cctweaked.version")}") { isTransitive = false }
    // JourneyMap's Fabric API jar needs a newer Loom to remap; its NeoForge jar is in Mojang names already.
    compileOnly("info.journeymap:journeymap-api-neoforge:${rootProject.property("journeymap.api.version")}") { isTransitive = false }
    testCompileOnly("info.journeymap:journeymap-api-neoforge:${rootProject.property("journeymap.api.version")}") { isTransitive = false }
    if (project.hasProperty("journeymapRuntime")) {
        val journeymap = "maven.modrinth:journeymap:${rootProject.property("journeymap.fabric.version")}"
        modLocalRuntime(journeymap)
        modLocalRuntime(nestedJars(journeymap, "journeymap"))
    }
    if (project.hasProperty("xaeroRuntime")) {
        val xaero = "maven.modrinth:xaeros-minimap:${rootProject.property("xaero.fabric.version")}"
        modLocalRuntime(xaero)
        modLocalRuntime(nestedJars(xaero, "xaero"))
    }
    // LambDynamicLights ships Fabric and NeoForge builds in one jar; take the Fabric one.
    if (project.hasProperty("dynamiclightsRuntime")) {
        modLocalRuntime(flattenedDevJars("maven.modrinth:lambdynamiclights:${rootProject.property("lambdynamiclights.version")}", "lambdynamiclights") { !it.contains("neoforge") && !it.contains("mojmap") })
    }
    if (project.hasProperty("farmersdelightRuntime")) {
        modLocalRuntime(flattenedDevJars("maven.modrinth:farmers-delight-refabricated:${rootProject.property("farmersdelight.fabric.version")}", "farmersdelight"))
    }
    if (project.hasProperty("irisRuntime")) {
        modLocalRuntime(flattenedDevJars("maven.modrinth:iris:${rootProject.property("iris.fabric.version")}", "iris"))
        modLocalRuntime(flattenedDevJars("maven.modrinth:sodium:${rootProject.property("sodium.fabric.version")}", "sodium"))
    }
    if (project.hasProperty("distanthorizonsRuntime")) modLocalRuntime("maven.modrinth:distanthorizons:${rootProject.property("distanthorizons.version")}")
    compileOnly("dev.ryanhcode.sable-companion:sable-companion-common-1.21.1:${rootProject.property("sable.companion.version")}") { isTransitive = false }
    testCompileOnly("dev.ryanhcode.sable-companion:sable-companion-common-1.21.1:${rootProject.property("sable.companion.version")}") { isTransitive = false }
    // The shared check calls Sable's assembly API; NeoForge's jar is in Mojang names, so it compiles the Fabric test too.
    testCompileOnly("maven.modrinth:sable:${rootProject.property("sable.neoforge.version")}") { isTransitive = false }
    if (project.hasProperty("sableRuntime")) modLocalRuntime(flattenedDevJars("maven.modrinth:sable:${rootProject.property("sable.fabric.version")}", "sable"))
    if (project.hasProperty("lootrRuntime")) modLocalRuntime("maven.modrinth:lootr:${rootProject.property("lootr.fabric.version")}")
    "modTestCompileOnly"("maven.modrinth:refined-storage:${rootProject.property("refinedstorage.fabric.version")}") { isTransitive = false }
    if (project.hasProperty("refinedstorageRuntime")) {
        val refinedstorage = "maven.modrinth:refined-storage:${rootProject.property("refinedstorage.fabric.version")}"
        modLocalRuntime(refinedstorage) { isTransitive = false }
        modLocalRuntime(nestedJars(refinedstorage, "refinedstorage"))
    }
    if (project.hasProperty("cctweakedRuntime")) {
        modLocalRuntime("maven.modrinth:cc-tweaked:${rootProject.property("cctweaked.fabric.version")}")
        // CC nests these, and the dev runtime does not unpack nested jars.
        runtimeOnly("cc.tweaked:cobalt:0.9.3")
        runtimeOnly("com.electronwill.night-config:core:3.6.7")
        runtimeOnly("com.electronwill.night-config:toml:3.6.7")
        runtimeOnly("com.jcraft:jzlib:1.1.3")
        runtimeOnly("io.netty:netty-codec-http:4.1.97.Final")
        runtimeOnly("io.netty:netty-codec-socks:4.1.97.Final")
        runtimeOnly("io.netty:netty-handler-proxy:4.1.97.Final")
    }
    if (project.hasProperty("voicechatRuntime")) modLocalRuntime("maven.modrinth:simple-voice-chat:${rootProject.property("voicechat.fabric.version")}")
    // Optional GeckoLib support for fitting space gear to model bones.
    modCompileOnly("software.bernie.geckolib:geckolib-fabric-${rootProject.property("minecraft.version")}:${rootProject.property("geckolib.fabric.version")}") { isTransitive = false }
    // Add GeckoLib to runClient with -PgeckolibRuntime.
    "modTestCompileOnly"("software.bernie.geckolib:geckolib-fabric-${rootProject.property("minecraft.version")}:${rootProject.property("geckolib.fabric.version")}") { isTransitive = false }
    if (project.hasProperty("geckolibRuntime")) {
        modLocalRuntime("software.bernie.geckolib:geckolib-fabric-${rootProject.property("minecraft.version")}:${rootProject.property("geckolib.fabric.version")}") { isTransitive = false }
    }

    modCompileOnly("me.shedaniel:RoughlyEnoughItems-api-fabric:${rootProject.property("rei.version")}")
    modCompileOnly("me.shedaniel:RoughlyEnoughItems-default-plugin-fabric:${rootProject.property("rei.version")}")
    if (runRei) modLocalRuntime("me.shedaniel:RoughlyEnoughItems-fabric:${rootProject.property("rei.version")}")

    modCompileOnly("mezz.jei:jei-${rootProject.property("minecraft.version")}-fabric-api:${rootProject.property("jei.version")}")
    if (runJei) modLocalRuntime("mezz.jei:jei-${rootProject.property("minecraft.version")}-fabric:${rootProject.property("jei.version")}")

    modCompileOnly("dev.emi:emi-fabric:${rootProject.property("emi.version")}:api")
    if (runEmi) modLocalRuntime("dev.emi:emi-fabric:${rootProject.property("emi.version")}")

    testImplementation("net.fabricmc:fabric-loader-junit:${rootProject.property("loader.version")}")

    common(project(path = ":common", configuration = "namedElements")) { isTransitive = false }
    shadowCommon(project(path = ":common", configuration = "transformProductionFabric")) { isTransitive = false }
}

tasks.processResources {
    val properties = mapOf(
        "version" to project.version,
        "fabricVersion" to rootProject.property("fabric.version"),
        "minecraftVersion" to rootProject.property("minecraft.version"),
        "architecturyVersion" to rootProject.property("architectury.version"),
        "machineLibVersion" to rootProject.property("machinelib.version").toString().substringBefore('+'),
        "energyVersion" to rootProject.property("energy.version")
    )
    inputs.properties(properties)
    filesMatching("fabric.mod.json") { expand(properties) }
}

tasks.test {
    useJUnitPlatform()
    // The optional GeckoLib dummy is not on the unit-test runtime classpath.
    exclude("dev/galacticraft/test/geckolib/**")
    // Compat checks and their gametest helpers link against optional mod APIs that are compile-only here.
    exclude("dev/galacticraft/test/compat/**")
    exclude("dev/galacticraft/mod/gametest/ComputerCraftLookup*")
    exclude("dev/galacticraft/mod/gametest/ThermooEvents*")
    workingDir = rootProject.file("run")
    doFirst { workingDir.mkdirs() }
}

tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar") {
    inputFile.set(tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar").flatMap { it.archiveFile })
    dependsOn("shadowJar")
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    exclude("architectury.common.json")
    configurations = listOf(shadowCommon)
    archiveClassifier.set("dev-shadow")
}

tasks.named<Jar>("sourcesJar") {
    from(project(":common").extensions.getByType<SourceSetContainer>()["main"].allSource)
}

// The server compat checks as a stand-alone mod in intermediary names, for a real Fabric server:
// ./gradlew :fabric:remapCompatCheckJar, then drop the jar beside the release jar.
val compatCheckJar = tasks.register<Jar>("compatCheckJar") {
    archiveClassifier.set("compat-checks-dev")
    from(sourceSets.test.get().output) {
        include("dev/galacticraft/test/compat/*.class", "dev/galacticraft/mod/compat/CompatServerTestFabric*.class")
    }
    from(file("src/compatcheck"))
}
tasks.register<net.fabricmc.loom.task.RemapJarTask>("remapCompatCheckJar") {
    dependsOn(compatCheckJar)
    inputFile.set(compatCheckJar.flatMap { it.archiveFile })
    archiveClassifier.set("compat-checks")
    addNestedDependencies.set(false)
}


plugins {
	id("mod-platform")
	id("dev.kikugie.loom-back-compat")
}

stonecutter {
	replacements.string(current.parsed >= "1.21.11") {
		replace("ResourceLocation", "Identifier")
		replace("location()", "identifier()")
	}
	replacements.string(current.parsed >= "26.1.2") {
		replace("FabricDataOutput", "FabricPackOutput")
	}
}

platform {
	loader = "fabric"
	dependencies {
		required("minecraft") {
			fabricLikeVersionRange = prop("deps.minecraft")
		}
		required("fabric-api") {
			slug("fabric-api")
			fabricLikeVersionRange = ">=${prop("deps.fabric-api")}"
		}
		required("fabricloader") {
			fabricLikeVersionRange = ">=${prop("deps.fabric-loader")}"
		}
		optional("modmenu") {}
	}
}

loom {
	accessWidenerPath = rootProject.file("src/main/resources/aw/${sc.current.version}.accesswidener")
	val devJvmArgs = propsList("mod", "dev_jvm_args") +
		propsList("mod", "dev_jvm_args_mixin_debug")
	runs.named("client") {
		client()
		generateRunConfig.set(true)
		runDirectory.set(layout.projectDirectory.dir("run"))
		programArguments.add("--username=Dev")
		jvmArguments.addAll(devJvmArgs)
		displayName.set("Fabric Client")
	}
	runs.named("server") {
		server()
		generateRunConfig.set(true)
		runDirectory.set(layout.projectDirectory.dir("run"))
		jvmArguments.addAll(devJvmArgs)
		displayName.set("Fabric Server")
	}
}

fabricApi {
	configureDataGeneration {
		outputDirectory = file("${rootDir}/versions/datagen/${sc.current.version}/src/main/generated")
		client = true
	}
}

repositories {
	mavenCentral()
	strictMaven("https://api.modrinth.com/maven", "maven.modrinth") {name = "Modrinth"}
	strictMaven("https://maven.terraformersmc.com/", "com.terraformersmc") {name = "Terraformers"}
	strictMaven("https://isxander.dev", "dev.isxander") {name = "Xander Maven"}
	strictMaven("https://caffeinemc.net", "net.caffeinemc") {name = "CaffeineMC"}
	strictMaven("https://caffeinemc.net", "net.caffeinemc") {name = "CaffeineMC Snapshots"}
}

configurations.all {
	resolutionStrategy {
		force("net.fabricmc:fabric-loader:${prop("deps.fabric-loader")}")
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
	if (sc.current.parsed < "26") {
		mappings(loom.layered {
			officialMojangMappings()
			if (sc.properties.contains("deps.parchment"))
				parchment("org.parchmentmc.data:parchment-${prop("deps.parchment")}@zip")
		})
	}

	modImplementation("net.fabricmc:fabric-loader:${prop("deps.fabric-loader")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
	// implementation(libs.moulberry.mixinconstraints)
	// include(libs.moulberry.mixinconstraints)

	compileOnly("com.google.code.findbugs:jsr305:3.0.2")

	compileOnly("io.github.llamalad7:mixinextras-common:${property("mixin_extras_version")}")
	annotationProcessor("io.github.llamalad7:mixinextras-common:${property("mixin_extras_version")}")
	implementation(libs.moulberry.mixinconstraints)
	include(libs.moulberry.mixinconstraints)

	modCompileOnly("com.terraformersmc:modmenu:${prop("deps.modmenu")}")
	modLocalRuntime("com.terraformersmc:modmenu:${prop("deps.modmenu")}")

//	compileOnly("net.caffeinemc:sodium-fabric-mod:${property("sodium_version")}")
	modCompileOnly("maven.modrinth:sodium:${property("sodium_version")}")
	modCompileOnly("maven.modrinth:yacl:${property("yacl_version")}")

	if (sc.current.parsed >= "1.21.1") {
		modCompileOnly("maven.modrinth:sable:${property("sable_version")}")
	}

	modCompileOnly("maven.modrinth:supplementaries:${property("supplementaries_version")}")
	modCompileOnly("maven.modrinth:moonlight:${property("moonlight_version")}")
	modCompileOnly("maven.modrinth:raised:${property("raised_version")}")

	modCompileOnly("maven.modrinth:emi:${property("emi_version")}")
	modCompileOnly("maven.modrinth:reliable-emi:${property("remi_version")}")
//
//	modImplementation("maven.modrinth:veil:${property("veil_version")}")

//	modCompileOnly("maven.modrinth:supplementaries-squared:1uYFhgHN")

	if (sc.current.parsed >= "1.20.1") {
		modCompileOnly("maven.modrinth:accessories:${property("accessories_version")}")
		modCompileOnly("maven.modrinth:owo-lib:${property("owo_version")}")
	}

	compileOnly("maven.modrinth:caverns-and-chasms:bVK4SxKp")
	compileOnly("maven.modrinth:clayworks:4.0.3")
}

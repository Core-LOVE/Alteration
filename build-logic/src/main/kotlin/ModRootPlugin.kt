import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import me.modmuss50.mpp.ModPublishExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.getByType

class ModRootPlugin : Plugin<Project> {
	override fun apply(project: Project) {
		with(project) {
			val stonecutter = extensions.getByType<StonecutterControllerExtension>()
			val properties = stonecutter.properties
			val modVersion = properties.getAs<String>("mod.version")
			val channelTag = properties.getAs<String>("mod.channel_tag")
			val changelogText = file("CHANGELOG.md").takeIf { it.exists() }?.readText() ?: ""
			val githubToken = provider {env("GITHUB_TOKEN")}

			extensions.configure<ModPublishExtension>("publishMods") {
				dryRun = envTrue("PUB_DRY_RUN") || !envTrue("PUB_GITHUB_ENABLE")
				version = modVersion
				changelog.set(changelogText)
				type = releaseTypeFromChannelTag(channelTag)

				val repo = properties.getAs<String>("mod.sources_url").removePrefix("https://github.com/").removeSuffix("/")

				if (envTrue("PUB_GITHUB_ENABLE")) {
					github {
						accessToken = githubToken
						repository = providers.environmentVariable("GITHUB_REPOSITORY").orElse(repo)
						commitish = providers.environmentVariable("GITHUB_SHA").orElse("main")
						tagName = providers.environmentVariable("GITHUB_REF_NAME").orElse("v$modVersion")
						allowEmptyFiles = true
					}
				}
			}

			tasks.matching { it.name in setOf("publishMods", "publishModrinth", "publishCurseforge") }.configureEach {
				val taskName = name

				dependsOn(
					provider {
						stonecutter.versions.filter{isPublishAllowed(it.project, it.version)}.map{":${it.project}:$taskName"}
					}
				)
			}

			stonecutter.tasks {
				order("publishModrinth") {isPublishAllowed(metadata.project, metadata.version)}
				order("publishCurseforge") {isPublishAllowed(metadata.project, metadata.version)}
			}

			tasks.register("runActiveClient") {
				group = "stonecutter"
				description = "Run client of the active Stonecutter version"
				dependsOn(stonecutter.active!!.project + ":runClient")
			}
			tasks.register("runActiveServer") {
				group = "stonecutter"
				description = "Run server of the active Stonecutter version"
				dependsOn(stonecutter.active!!.project + ":runServer")
			}

			for (version in stonecutter.versions.map { it.version }.distinct()) tasks.register("publish$version") {
				group = "publishing"
				dependsOn(stonecutter.tasks.names("publishMods") { metadata.version == version })
			}
		}
	}
}

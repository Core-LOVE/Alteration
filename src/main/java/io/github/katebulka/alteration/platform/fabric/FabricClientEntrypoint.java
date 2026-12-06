package io.github.katebulka.alteration.platform.fabric;


//? fabric {
/*import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import io.github.katebulka.alteration.AlterationMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Entrypoint("client")
public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
			new IdentifiableResourceReloadListener() {
				@Override
				public ResourceLocation getFabricId() {
					return ResourceLocation.fromNamespaceAndPath(AlterationMod.MOD_ID, "client_reload");
				}

				@Override
				public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepProfiler, ProfilerFiller reloadProfiler, Executor bgExecutor, Executor gameExecutor) {
					return barrier.wait(null);
				}
			}
		);

		AlterationMod.onInitializeClient();
	}

}
*///?}

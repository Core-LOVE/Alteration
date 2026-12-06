package io.github.katebulka.alteration.compat.yacl;

//? fabric {
/*import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import io.github.katebulka.alteration.ModConfig;
import io.github.katebulka.alteration.ModConfigScreen;
import io.github.katebulka.alteration.ModHelper;

@Entrypoint("modmenu")
public class YACLCompat implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		if (!ModHelper.isModLoaded("yet_another_config_lib_v3")) {
			return parent -> null;
		}

		return ModConfigScreen::createScreen;
	}
}
*///?}

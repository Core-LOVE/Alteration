package io.github.katebulka.alteration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import io.github.katebulka.alteration.compat.accessories.AccessoriesCompat;
import io.github.katebulka.alteration.other.ConfigOption;

import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModConfig {
	private static final TypeAdapter<Color> COLOR_ADAPTER = new TypeAdapter<>() {
		@Override
		public void write(JsonWriter out, Color value) throws IOException {
			if (value == null) {
				out.nullValue();
				return;
			}

			out.value(value.getRGB());
		}

		@Override
		public Color read(JsonReader in) throws IOException {
			if (in.peek() == JsonToken.NULL) {
				in.nextNull();
				return null;
			}

			return new Color(in.nextInt(), true);
		}
	};

	private static final Gson GSON = new GsonBuilder()
			.setPrettyPrinting()
			.registerTypeAdapter(Color.class, COLOR_ADAPTER)
			.create();

	private static final File CONFIG_FILE = ModHelper.getConfigDirectory().resolve("alteration.json").toFile();
	public static ModConfig INSTANCE = new ModConfig();

	public enum ServerEntryRenderPos {
		AFTER_NAME,
		BEHIND_COUNT,
		LEFT,
		RIGHT
	}

	public enum WorldEntryRenderPos {
		TOP_RIGHT,
		LEFT,
		RIGHT
	}

	public enum GunpowderBlockInteraction {
		NONE,
		DESTROY,
		EXPLODE
	}

	public enum Registration {
		ENABLED,
		HIDDEN,
		DISABLED
	}

	public enum CopperOxidize {
		DEFAULT,
		ONLY_NEXT_TO_WATER,
		FASTER_TO_WATER
	}

	public enum BlackWhiteList {
		DISABLED,
		WHITELIST,
		BLACKLIST,
	}

	//

	@ConfigOption(key = "burst_door", category = "gameplay", group = "burst_door")
	public boolean burstDoor = true;

	@ConfigOption(key = "close_doors", category = "gameplay", group = "burst_door")
	public boolean closeDoors = true;

	@ConfigOption(key = "affect_trapdoors", category = "gameplay", group = "burst_door")
	public boolean affectTrapdoors = true;

	@ConfigOption(key = "affect_nearby_doors", category = "gameplay", group = "burst_door")
	public boolean affectNearbyDoors = true;

	@ConfigOption(key = "change_gravity", category = "gameplay", group = "terraria_space")
	public boolean changeGravity = true;

	@ConfigOption(key = "change_gravity_min_y", category = "gameplay", min = -9999F, max = 9999F, group = "terraria_space")
	public int changeGravityMinY = 256;

	@ConfigOption(key = "change_gravity_max_y", category = "gameplay", min = -9999F, max = 9999F, group = "terraria_space")
	public int changeGravityMaxY = 320;

	@ConfigOption(key = "gravity", category = "gameplay", min = 0f, max = 1f, group = "terraria_space")
	public double gravity = 0.3D;

	@ConfigOption(key = "affect_particles", category = "visual", group = "terraria_space")
	public boolean gravityAffectParticles = true;

	@ConfigOption(key = "item_ignore_blocks", category = "gameplay", group = "qol")
	public boolean itemIgnoreBlocks = true;

	@ConfigOption(key = "easy_block_replace", category = "gameplay", group = "qol")
	public boolean easyBlockReplace = true;

	@ConfigOption(key = "fire_immune_items", category = "gameplay", group = "qol")
	public boolean fireImmuneItems = true;

//	@ConfigOption(key = "mixed_lights", category = "visual", group = "terraria_lighting")
//	public boolean mixedLights = false;
//
//	@ConfigOption(key = "flat_strength", category = "visual", min = 0f, max = 1f, group = "terraria_lighting")
//	public float flatStrength = 0.75f;

	@ConfigOption(key = "render_empty_air", category = "visual", group = "oxygen_bar_backport")
	public boolean renderEmptyBubbles = true;

	@ConfigOption(key = "better_trim_tooltip", category = "visual", group = "tooltip")
	public boolean betterTrimTooltip = true;

	@ConfigOption(key = "banner_tooltip", category = "visual", group = "tooltip")
	public boolean bannerTooltip = true;

	@ConfigOption(key = "book_tooltip", category = "visual", group = "tooltip")
	public boolean bookTooltip = true;

	@ConfigOption(key = "book_tooltip_lines", category = "visual", min = 1f, max = 14f, group = "tooltip")
	public int bookTooltipLines = 7;

	@ConfigOption(key = "tooltip_can_expand", category = "visual", group = "tooltip")
	public boolean tooltipCanExpand = true;

	@ConfigOption(key = "play_ui_bubble_pop", category = "audial", group = "oxygen_bar_backport")
	public boolean playUiBubblePop = true;

	@ConfigOption(key = "play_ui_bubble_pop_outside", category = "audial", group = "oxygen_bar_backport")
	public boolean playUiBubblePopOutside = false;

	@ConfigOption(key = "play_heal_sound", category = "audial", group = "qol")
	public boolean playHealSound = true;

	@ConfigOption(key = "hover_text_color_enabled", category = "visual", group = "nostalgia")
	public boolean hoverTextColorEnabled = true;

	@ConfigOption(key = "hover_text_color", category = "visual", group = "nostalgia")
	public Color hoverTextColor = new Color(255, 255, 84);

	@ConfigOption(key = "sound_proof", category = "audial", group = "sound_proof")
	public boolean soundProof = true;

	@ConfigOption(key = "sound_proof_distance", category = "audial", min = 0F, max = 1F, group = "sound_proof")
	public float soundProofDistance = 1.0F;

	@ConfigOption(key = "sound_proof_interval", category = "audial", min = 0F, max = 1F, group = "sound_proof")
	public float soundProofInterval = 0.5F;

	@ConfigOption(key = "ao_falling_blocks", category = "visual", group = "qol")
	public boolean aoFallingBlocks = true;

	@ConfigOption(key = "sticky_chains", category = "gameplay", group = "qol")
	public boolean stickyChains = true;

	@ConfigOption(key = "support_block", category = "content", block = "support")
	public Registration supportBlock = Registration.ENABLED;

	@ConfigOption(key = "redstone_dust_block", category = "content", block = "redstone_sand")
	public Registration redstoneDustBlock = Registration.ENABLED;

//	@ConfigOption(key = "play_time", category = "visual")
//	public boolean playTime = true;
//
//	@ConfigOption(key = "play_time_color", category = "visual")
//	public Color playTimeColor = new Color(128, 128, 128);

//	@ConfigOption(key = "world_play_time_position", category = "visual")
//	public WorldEntryRenderPos worldPlayTimePosition = WorldEntryRenderPos.TOP_RIGHT;

//	@ConfigOption(key = "server_play_time_position", category = "visual")
//	public ServerEntryRenderPos serverPlayTimePosition = ServerEntryRenderPos.AFTER_NAME;

	@ConfigOption(key = "chains_suspend_falling", category = "gameplay", group = "qol")
	public boolean chainsSuspendFalling = true;

	@ConfigOption(key = "darker_ao", category = "visual", group = "nostalgia")
	public boolean darkerAmbientOcclusion = true;

	@ConfigOption(key = "darker_water", category = "visual", group = "nostalgia")
	public boolean darkerWater = true;

	@ConfigOption(key = "shady_faces", category = "visual", group = "nostalgia")
	public boolean shadyFaces = true;

	@ConfigOption(key = "gunpowder_block_reaction", category = "integration")
	public GunpowderBlockInteraction gunpowderBlockReaction = GunpowderBlockInteraction.DESTROY;

	@ConfigOption(key = "stripped_bonemeal", category = "gameplay", group = "qol")
	public boolean strippedLogBonemeal = true;

	@ConfigOption(key = "lightning_prevention", category = "gameplay", group = "qol")
	public boolean lightningPrevention = true;

	@ConfigOption(key = "hotbar_numbers", category = "visual", group = "hotbar_number")
	public boolean hotbarNumbers = true;

	@ConfigOption(key = "hotbar_number_shadow", category = "visual", group = "hotbar_number")
	public boolean hotbarNumberShadow = true;

	@ConfigOption(key = "hotbar_number_behind", category = "visual", group = "hotbar_number")
	public boolean hotbarNumberBehind = false;

	@ConfigOption(key = "hotbar_number_when_no_item", category = "visual", group = "hotbar_number")
	public boolean hotbarNumberWhenNoItem = true;

	@ConfigOption(key = "hotbar_number_selected_override", category = "visual", group = "hotbar_number")
	public boolean hotbarNumberSelectedOverride = false;

	@ConfigOption(key = "hotbar_number_hotkeys", category = "visual", group = "hotbar_number")
	public boolean hotbarNumberHotkeys = true;

	@ConfigOption(key = "hotbar_number_scale", category = "visual", min = 0F, max = 2F, group = "hotbar_number")
	public float hotbarNumberScale = 1.0F;

	@ConfigOption(key = "hotbar_number_scale_selected", category = "visual", min = 0F, max = 2F, group = "hotbar_number")
	public float hotbarNumberScaleSelected = 1.25F;

	@ConfigOption(key = "hotbar_number_color", category = "visual", group = "hotbar_number")
	public Color hotbarNumberColor = new Color(255, 255, 255, 127);

	@ConfigOption(key = "hotbar_number_color_selected", category = "visual", group = "hotbar_number")
	public Color hotbarNumberColorSelected = new Color(255, 255, 84, 220);

	@ConfigOption(key = "hotbar_number_offset_x", category = "visual", min = -4f, max = 16f, group = "hotbar_number")
	public int hotbarNumberOffsetX = 1;

	@ConfigOption(key = "hotbar_number_offset_y", category = "visual", min = -4f, max = 16f, group = "hotbar_number")
	public int hotbarNumberOffsetY = 0;

	@ConfigOption(key = "hotbar_number_align_x", category = "visual", min = -4f, max = 16f, group = "hotbar_number")
	public float hotbarNumberAlignX = 0.0f;

	@ConfigOption(key = "hotbar_number_align_y", category = "visual", min = -4f, max = 16f, group = "hotbar_number")
	public float hotbarNumberAlignY = 0.0f;

	@ConfigOption(key = "hotbar_number_easing", category = "visual", min = 0f, max = 1f, group = "hotbar_number")
	public float hotbarNumberEasing = 0.3f;

	@ConfigOption(key = "accessories_slots", category = "integration")
	public List<String> accessoriesSlots = new ArrayList<>(List.of());

	@ConfigOption(key = "door_on_stairs", category = "gameplay", group = "qol")
	public boolean doorOnStairs = true;

	@ConfigOption(key = "lod_bias", category = "visual", group = "qol", min = -4F, max = 4F)
	public float lodBias = 0.0F;

	@ConfigOption(key = "item_shadows", category = "visual", group = "nostalgia")
	public boolean itemShadows = true;

	@ConfigOption(key = "block_items_flat", category = "visual", group = "nostalgia")
	public boolean blockItemsFlat = false;

	@ConfigOption(key = "classic_draw", category = "visual", group = "nostalgia")
	public boolean classicDraw = false;

	@ConfigOption(key = "rotating_items", category = "visual", group = "nostalgia")
	public boolean rotatingItems = false;

	@ConfigOption(key = "flat_held_items", category = "visual", group = "nostalgia")
	public boolean flatHeldItems = false;

	@ConfigOption(key = "retro_bobbing", category = "visual", group = "nostalgia")
	public boolean retroBobbing = false;

	@ConfigOption(key = "flat_items_list_mode", category = "visual", group = "nostalgia")
	public BlackWhiteList flatItemListMode = BlackWhiteList.DISABLED;

	@ConfigOption(key = "flat_items_list", category = "visual")
	public List<String> flatItemList = new ArrayList<>(List.of());

	@ConfigOption(key = "creative_inventory_rows", category = "visual", min = 3f, max = 12f, group = "nostalgia")
	public int creativeInventoryRows = 5;

	@ConfigOption(key = "creative_inventory_no_saved_hotbars", category = "visual", group = "nostalgia")
	public boolean creativeInventoryNoSavedHotbars = false;

	@ConfigOption(key = "copper_oxidize", category = "gameplay", group = "qol")
	public CopperOxidize copperOxidize = CopperOxidize.FASTER_TO_WATER;

	@ConfigOption(key = "bundle_jumble", category = "gameplay", group = "bundle")
	public boolean bundlesJumble = true;

	@ConfigOption(key = "bundle_refill_searches_hotbar", category = "gameplay", group = "bundle")
	public boolean bundlesRefillSearchesHotbar = false;

	@ConfigOption(key = "bundle_shift_drops_items", category = "gameplay", group = "bundle")
	public boolean bundlesShiftDropItems = false;

	@ConfigOption(key = "bundle_automatic_refill", category = "gameplay", group = "bundle")
	public boolean bundlesAutomaticRefill = true;

	@ConfigOption(key = "emi_redesign", category = "integration", group = "emi")
	public boolean emiRedesign = true;

//	@ConfigOption(key = "emi_title_text_color", category = "integration", group = "emi")
//	public Color emiTitleTextColor = new Color(252, 252, 252);

//	@ConfigOption(key = "gunpowder_interaction", category = "interaction")
//	public enum gunpowderInteraction {
//
//	}

//	@ConfigOption(key = "chainmailed", category = "gameplay")
//	public boolean chainmailed = true;
//
//	@ConfigOption(key = "chainmailed_sounds", category = "gameplay")
//	public boolean chainmailedSounds = true;

	//

	public static void load() {
		if (CONFIG_FILE.exists()) {
			try (FileReader reader = new FileReader(CONFIG_FILE)) {
				INSTANCE = GSON.fromJson(reader, ModConfig.class);
				if (INSTANCE == null) {
					INSTANCE = new ModConfig();
				}
			} catch (Exception e) {
				AlterationMod.LOGGER.error(e.getMessage());
				INSTANCE = new ModConfig();
				save();
			}
		} else {
			INSTANCE = new ModConfig();
			save();
		}

		AccessoriesCompat.reload();
	}

	public static void save() {
		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(INSTANCE, writer);
		} catch (IOException e) {
			AlterationMod.LOGGER.error("Failed to save Alteration config!", e);
		}

		AccessoriesCompat.reload();
	}
}

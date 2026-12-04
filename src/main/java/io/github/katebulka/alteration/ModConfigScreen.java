package io.github.katebulka.alteration;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.ControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import io.github.katebulka.alteration.compat.yacl.CustomYACLScreen;
import io.github.katebulka.alteration.other.ConfigOption;
import io.github.katebulka.alteration.compat.yacl.IconEnumController;
import io.github.katebulka.alteration.compat.yacl.IconInterface;
import io.github.katebulka.alteration.compat.yacl.IconInterfaceProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.awt.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ModConfigScreen {
	private static final Map<String, String> CATEGORY_KEYS = new LinkedHashMap<>() {{
		put("content", "config.alteration.category.content");
		put("gameplay", "config.alteration.category.gameplay");
		put("visual", "config.alteration.category.visual");
		put("audial", "config.alteration.category.audial");
		put("integration", "config.alteration.category.integration");
	}};

	@SuppressWarnings("unchecked")
	private static <E extends Enum<E>> IconInterfaceProvider<E> resolveIconProvider(ConfigOption ann) {
		Class<?> clazz = ann.icon();

		if (clazz == IconInterfaceProvider.None.class) return null;

		try {
			return (IconInterfaceProvider<E>) clazz.getDeclaredConstructor().newInstance();
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}


	public static Screen createScreen(Screen parent) {
		YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
				.title(Component.translatable("config.alteration.title"))
				.save(ModConfig::save);

		Map<String, ConfigCategory.Builder> categories = new LinkedHashMap<>();
		Map<String, Map<String, OptionGroup.Builder>> groups = new LinkedHashMap<>();

		CATEGORY_KEYS.forEach((id, key) -> {
			categories.put(id, ConfigCategory.createBuilder().name(Component.translatable(key)));
			groups.put(id, new LinkedHashMap<>());
		});

		for (Field field : ModConfig.class.getDeclaredFields()) {
			ConfigOption ann = field.getAnnotation(ConfigOption.class);

			if (ann == null || Modifier.isStatic(field.getModifiers())) continue;

			field.setAccessible(true);
			ConfigCategory.Builder cat = categories.get(ann.category());

			if (cat == null) {
				throw new IllegalStateException(ann.category());
			}

			Option<?> option = buildOption(field, ann);

			if (ann.group().isEmpty()) {
				cat.option(option);
			} else {
				OptionGroup.Builder group = groups.get(ann.category())
						.computeIfAbsent(ann.group(), groupKey -> OptionGroup.createBuilder()
								.name(Component.translatable("config.alteration.group." + groupKey))
								.collapsed(false)
						);

				group.option(option);
			}
		}

		groups.forEach((id, g) -> {
			ConfigCategory.Builder cat = categories.get(id);
			g.values().forEach(gbuilder -> cat.group(gbuilder.build()));
		});

		categories.values().forEach(c -> builder.category(c.build()));

		return new CustomYACLScreen(builder.build(), parent);
	}

	private static Option<Boolean> buildBoolean(Field field, ConfigOption ann) {
		return Option.<Boolean>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, Boolean.class),
						() -> (Boolean) get(field),
						v -> set(field, v))
				.controller(TickBoxControllerBuilder::create)
				.build();
	}

	private static Option<Float> buildFloat(Field field, ConfigOption ann) {
		return Option.<Float>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, Float.class),
						() -> (Float) get(field),
						v -> set(field, v))
				.controller(o -> FloatFieldControllerBuilder.create(o)
						.range(ann.min(), ann.max()))
				.build();
	}

	@SuppressWarnings("unchecked")
	private static <T> Class<T> resolveListElementType(Field field) {
		if (field.getGenericType() instanceof ParameterizedType pt) {
			Type arg = pt.getActualTypeArguments()[0];
			if (arg instanceof Class<?> clazz) {
				return (Class<T>) clazz;
			}
		}

		throw new IllegalStateException(field.getName());
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static <T> ControllerBuilder<T> listController(Option<T> opt, Class<T> type, ConfigOption ann) {
		if (type == String.class) return (ControllerBuilder<T>) StringControllerBuilder.create((Option<String>) opt);
		if (type == Integer.class) return (ControllerBuilder<T>) IntegerSliderControllerBuilder.create((Option<Integer>) opt).range((int) ann.min(), (int) ann.max()).step((int) ann.interval());
		if (type == Double.class) return (ControllerBuilder<T>) DoubleSliderControllerBuilder.create((Option<Double>) opt).range((double) ann.min(), (double) ann.max()).step((double) ann.interval());
		if (type == Float.class) return (ControllerBuilder<T>) FloatFieldControllerBuilder.create((Option<Float>) opt).range(ann.min(), ann.max());
		if (type == Boolean.class) return (ControllerBuilder<T>) TickBoxControllerBuilder.create((Option<Boolean>) opt);
		if (type == Color.class) return (ControllerBuilder<T>) ColorControllerBuilder.create((Option<Color>) opt).allowAlpha(ann.allow_alpha());
		if (type.isEnum()) return enumController((Option) opt, (Class<Enum>) type, ann);

		throw new IllegalStateException(type.getName());
	}

	@SuppressWarnings("unchecked")
	private static <T> T listDefault(Class<T> type, ConfigOption ann) {
		if (type == String.class) return (T) "";
		if (type == Integer.class) return (T) Integer.valueOf((int) ann.min());
		if (type == Double.class) return (T) Double.valueOf(ann.min());
		if (type == Float.class) return (T) Float.valueOf(ann.min());
		if (type == Boolean.class) return (T) Boolean.FALSE;
		if (type == Color.class) return (T) Color.WHITE;
		if (type.isEnum()) return type.getEnumConstants()[0];

		throw new IllegalStateException(type.getName());
	}

	@SuppressWarnings("unchecked")
	private static <T> ListOption<T> buildList(Field field, ConfigOption ann) {
		Class<T> elementType = resolveListElementType(field);
		List<T> defaultList = (List<T>) defaultOf(field, List.class);

		return ListOption.<T>createBuilder()
				.name(name(ann))
				.description(desc(ann))
				.binding(
						new ArrayList<>(defaultList),
						() -> new ArrayList<>((List<T>) get(field)),
						v -> set(field, new ArrayList<>(v))
				)
				.controller(opt -> listController(opt, elementType, ann))
				.initial(listDefault(elementType, ann))
				.build();
	}

	private static Option<Integer> buildInteger(Field field, ConfigOption ann) {
		return Option.<Integer>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, Integer.class),
						() -> (Integer) get(field),
						v -> set(field, v))
				.controller(o -> IntegerSliderControllerBuilder.create(o)
						.range((int) ann.min(), (int) ann.max())
						.step((int) ann.interval())
				)
				.build();
	}

	private static Option<Double> buildDouble(Field field, ConfigOption ann) {
		return Option.<Double>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, Double.class),
						() -> (Double) get(field),
						v -> set(field, v))
				.controller(o -> DoubleSliderControllerBuilder.create(o)
						.range((double) ann.min(), (double) ann.max())
						.step((double) ann.interval())
				)
				.build();
	}

	private static Option<String> buildString(Field field, ConfigOption ann) {
		return Option.<String>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, String.class),
						() -> (String) get(field),
						v -> set(field, v))
				.controller(o -> StringControllerBuilder.create(o))
				.build();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static <E extends Enum<E>> ControllerBuilder<E> enumController(Option<E> opt, Class<E> clazz, ConfigOption ann) {
		IconInterfaceProvider<E> provider = resolveIconProvider(ann);
		String blockPath = ann.block().isEmpty() ? ann.key() : ann.block();
		Block block = BuiltInRegistries.BLOCK.get(AlterationMod.id(blockPath));

		Function<E, IconInterface> iconProvider = provider != null ? provider::getIcon
				: clazz == ModConfig.Registration.class
				? val -> val == ModConfig.Registration.DISABLED ? IconInterface.of(Blocks.BARRIER) : IconInterface.of(block)
				: val -> {
						ResourceLocation id = AlterationMod.id("textures/gui/" + val.name().toLowerCase() + ".png");
						return Minecraft.getInstance().getResourceManager().getResource(id).isPresent() ? IconInterface.of(id) : null;
				};

		return () -> new IconEnumController<>(opt, clazz, iconProvider);
	}

	@SuppressWarnings("unchecked")
	private static <E extends Enum<E>> Option<E> buildEnum(Field field, ConfigOption ann) {
		Class<E> clazz = (Class<E>) field.getType();

		return Option.<E>createBuilder()
				.name(name(ann))
				.description(desc(ann))
				.binding(
						defaultOf(field, clazz),
						() -> clazz.cast(get(field)),
						v -> set(field, v))
				.controller(opt -> enumController(opt, clazz, ann))
				.build();
	}

	private static Option<Color> buildColor(Field field, ConfigOption ann) {
		return Option.<Color>createBuilder()
				.name(name(ann)).description(desc(ann))
				.binding(
						defaultOf(field, Color.class),
						() -> (Color) get(field),
						v -> set(field, v))
				.controller(o -> ColorControllerBuilder.create(o).allowAlpha(ann.allow_alpha()))
				.build();
	}

	private static Option<?> buildOption(Field field, ConfigOption ann) {
		Class<?> t = field.getType();

		if (t == Color.class) {
			return buildColor(field, ann);
		}

		if (t == boolean.class) return buildBoolean(field, ann);
		if (t == float.class) return buildFloat(field, ann);
		if (t == int.class) return buildInteger(field, ann);
		if (t == double.class) return buildDouble(field, ann);
//		if (t == long.class) return buildLong(field, ann);
		if (t == String.class) return buildString(field, ann);
		if (t.isEnum()) return buildEnum(field, ann);
		if (t == List.class) return buildList(field, ann);

		throw new IllegalStateException("");
	}

	private static Component name(ConfigOption ann) {
		return Component.translatable("config.alteration.option." + ann.key());
	}

	private static OptionDescription desc(ConfigOption ann) {
		return OptionDescription.of(Component.translatable("config.alteration.tooltip." + ann.key()));
	}

	private static Object get(Field field) {
		try {
			return field.get(ModConfig.INSTANCE);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}

	private static void set(Field field, Object value) {
		try {
			field.set(ModConfig.INSTANCE, value);
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}

	private static <T> T defaultOf(Field field, Class<T> type) {
		try {
			return type.cast(field.get(new ModConfig()));
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
	}
}

package net.irisshaders.iris.uniforms;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.irisshaders.iris.gl.uniform.FloatSupplier;
import net.irisshaders.iris.gl.uniform.UniformHolder;
import net.irisshaders.iris.parsing.BiomeCategories;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.world.biome.Biome;
import net.irisshaders.iris.mixinterface.ExtendedBiome;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;

import static net.irisshaders.iris.gl.uniform.UniformUpdateFrequency.PER_TICK;

public class BiomeUniforms {
	private static final Object2IntMap<RegistryKey<Biome>> biomeMap = new Object2IntOpenHashMap<>();

	public static Object2IntMap<RegistryKey<Biome>> getBiomeMap() {
		return biomeMap;
	}

	public static void addBiomeUniforms(UniformHolder uniforms) {
		uniforms
			.uniform1i(PER_TICK, "biome", playerI(player ->
				biomeMap.getInt(player.getWorld().getBiome(player.getBlockPos()).getKey().orElse(null))))
			.uniform1i(PER_TICK, "biome_category", playerI(player -> {
				RegistryEntry<Biome> holder = player.getWorld().getBiome(player.getBlockPos());
				ExtendedBiome extendedBiome = ((ExtendedBiome) (Object) holder.value());
				if (extendedBiome.getBiomeCategory() == -1) {
					extendedBiome.setBiomeCategory(getBiomeCategory(holder).ordinal());
					return extendedBiome.getBiomeCategory();
				} else {
					return extendedBiome.getBiomeCategory();
				}
			}))
			.uniform1i(PER_TICK, "biome_precipitation", playerI(player -> {
				Biome.Precipitation precipitation = player.getWorld().getBiome(player.getBlockPos()).value().getPrecipitation(player.getBlockPos());
				return switch (precipitation) {
					case NONE -> 0;
					case RAIN -> 1;
					case SNOW -> 2;
				};
			}))
			.uniform1f(PER_TICK, "rainfall", playerF(player ->
				((ExtendedBiome) (Object) player.getWorld().getBiome(player.getBlockPos()).value()).getDownfall()))
			.uniform1f(PER_TICK, "temperature", playerF(player ->
				player.getWorld().getBiome(player.getBlockPos()).value().getTemperature()));
	}

	private static BiomeCategories getBiomeCategory(RegistryEntry<Biome> holder) {
		if (holder.isIn(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
			// Literally only the void has this...
			return BiomeCategories.NONE;
		} else if (holder.isIn(BiomeTags.VILLAGE_SNOWY_HAS_STRUCTURE)) {
			return BiomeCategories.ICY;
		} else if (holder.isIn(BiomeTags.IS_HILL)) {
			return BiomeCategories.EXTREME_HILLS;
		} else if (holder.isIn(BiomeTags.IS_TAIGA)) {
			return BiomeCategories.TAIGA;
		} else if (holder.isIn(BiomeTags.IS_OCEAN)) {
			return BiomeCategories.OCEAN;
		} else if (holder.isIn(BiomeTags.IS_JUNGLE)) {
			return BiomeCategories.JUNGLE;
		} else if (holder.isIn(BiomeTags.IS_FOREST)) {
			return BiomeCategories.FOREST;
		} else if (holder.isIn(BiomeTags.IS_BADLANDS)) {
			return BiomeCategories.MESA;
		} else if (holder.isIn(BiomeTags.IS_NETHER)) {
			return BiomeCategories.NETHER;
		} else if (holder.isIn(BiomeTags.IS_END)) {
			return BiomeCategories.THE_END;
		} else if (holder.isIn(BiomeTags.IS_BEACH)) {
			return BiomeCategories.BEACH;
		} else if (holder.isIn(BiomeTags.DESERT_PYRAMID_HAS_STRUCTURE)) {
			return BiomeCategories.DESERT;
		} else if (holder.isIn(BiomeTags.IS_RIVER)) {
			return BiomeCategories.RIVER;
		} else if (holder.isIn(BiomeTags.HAS_CLOSER_WATER_FOG)) {
			return BiomeCategories.SWAMP;
		} else if (holder.isIn(BiomeTags.PLAYS_UNDERWATER_MUSIC)) {
			return BiomeCategories.UNDERGROUND;
		} else if (holder.isIn(BiomeTags.WITHOUT_ZOMBIE_SIEGES)) {
			return BiomeCategories.MUSHROOM;
		} else if (holder.isIn(BiomeTags.IS_MOUNTAIN)) {
			return BiomeCategories.MOUNTAIN;
		} else {
			return BiomeCategories.PLAINS;
		}
	}

	static IntSupplier playerI(ToIntFunction<ClientPlayerEntity> function) {
		return () -> {
			ClientPlayerEntity player = MinecraftClient.getInstance().player;
			if (player == null) {
				return 0; // TODO: I'm not sure what I'm supposed to do here?
			} else {
				return function.applyAsInt(player);
			}
		};
	}

	static FloatSupplier playerF(ToFloatFunction<ClientPlayerEntity> function) {
		return () -> {
			ClientPlayerEntity player = MinecraftClient.getInstance().player;
			if (player == null) {
				return 0.0f; // TODO: I'm not sure what I'm supposed to do here?
			} else {
				return function.applyAsFloat(player);
			}
		};
	}

	@FunctionalInterface
	public interface ToFloatFunction<T> {
		/**
		 * Applies this function to the given argument.
		 *
		 * @param value the function argument
		 * @return the function result
		 */
		float applyAsFloat(T value);
	}
}

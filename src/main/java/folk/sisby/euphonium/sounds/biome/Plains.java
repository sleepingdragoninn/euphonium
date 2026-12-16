package folk.sisby.euphonium.sounds.biome;

import folk.sisby.euphonium.EuphoniumClient;
import folk.sisby.euphonium.helper.WorldHelper;
import folk.sisby.euphonium.sound.BiomeSound;
import folk.sisby.euphonium.sound.ISoundType;
import folk.sisby.euphonium.sound.SoundHandler;
import folk.sisby.euphonium.sound.SurfaceBiomeSound;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;

public class Plains implements ISoundType<BiomeSound> {
	public static final BiPredicate<Holder<Biome>, ResourceKey<Biome>> VALID_BIOME =
		(holder, key) -> key.equals(Biomes.PLAINS) || holder.is(ConventionalBiomeTags.IS_PLAINS);
	public static SoundEvent DAY_SOUND;
	public static SoundEvent NIGHT_SOUND;

	public Plains() {
		DAY_SOUND = SoundEvent.createVariableRangeEvent(EuphoniumClient.id("biome.plains.day"));
		NIGHT_SOUND = SoundEvent.createVariableRangeEvent(EuphoniumClient.id("biome.plains.night"));
	}

	@Override
	public void addSounds(SoundHandler<BiomeSound> handler) {
		// Day sound.
		handler.getSounds().add(new SurfaceBiomeSound(handler.getPlayer(), false) {
			@Nullable
			@Override
			public SoundEvent getSound() {
				return DAY_SOUND;
			}

			@Override
			public boolean isValidPlayerCondition() {
				return super.isValidPlayerCondition() && WorldHelper.isDay(player);
			}

			@Override
			public boolean isValidBiomeCondition(Holder<Biome> holder, ResourceKey<Biome> key) {
				return VALID_BIOME.test(holder, key);
			}
		});

		// Night sound.
		handler.getSounds().add(new SurfaceBiomeSound(handler.getPlayer(), false) {
			@Nullable
			@Override
			public SoundEvent getSound() {
				return NIGHT_SOUND;
			}

			@Override
			public boolean isValidPlayerCondition() {
				return super.isValidPlayerCondition() && WorldHelper.isNight(player);
			}

			@Override
			public boolean isValidBiomeCondition(Holder<Biome> holder, ResourceKey<Biome> key) {
				return VALID_BIOME.test(holder, key);
			}
		});
	}
}

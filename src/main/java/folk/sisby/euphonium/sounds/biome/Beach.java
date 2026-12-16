package folk.sisby.euphonium.sounds.biome;

import folk.sisby.euphonium.EuphoniumClient;
import folk.sisby.euphonium.helper.WorldHelper;
import folk.sisby.euphonium.sound.BiomeSound;
import folk.sisby.euphonium.sound.ISoundType;
import folk.sisby.euphonium.sound.SoundHandler;
import folk.sisby.euphonium.sound.SurfaceBiomeSound;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public class Beach implements ISoundType<BiomeSound> {
	public static final BiPredicate<Holder<Biome>, ResourceKey<Biome>> VALID_BIOME =
		(holder, key) -> key.equals(Biomes.BEACH) || key.equals(Biomes.STONY_SHORE);
	public static SoundEvent DAY_SOUND;
	public static SoundEvent NIGHT_SOUND;

	public Beach() {
		DAY_SOUND = SoundEvent.createVariableRangeEvent(EuphoniumClient.id("biome.beach.day"));
		NIGHT_SOUND = SoundEvent.createVariableRangeEvent(EuphoniumClient.id("biome.beach.night"));
	}

	@Override
	public void addSounds(SoundHandler<BiomeSound> handler) {
		// Day sound.
		handler.getSounds().add(new SurfaceBiomeSound(handler.getPlayer(), true) {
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
		handler.getSounds().add(new SurfaceBiomeSound(handler.getPlayer(), true) {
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

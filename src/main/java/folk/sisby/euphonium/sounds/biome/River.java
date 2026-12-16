package folk.sisby.euphonium.sounds.biome;

import folk.sisby.euphonium.EuphoniumClient;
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

public class River implements ISoundType<BiomeSound> {
	public static SoundEvent SOUND;
	public static BiPredicate<Holder<Biome>, ResourceKey<Biome>> VALID_BIOME =
		(holder, key) -> key.equals(Biomes.RIVER) || holder.is(ConventionalBiomeTags.IS_RIVER);

	public River() {
		SOUND = SoundEvent.createVariableRangeEvent(EuphoniumClient.id("biome.river"));
	}

	@Override
	public void addSounds(SoundHandler<BiomeSound> handler) {
		handler.getSounds().add(new SurfaceBiomeSound(handler.getPlayer(), true) {
			@Nullable
			@Override
			public SoundEvent getSound() {
				return SOUND;
			}

			@Override
			public boolean isValidBiomeCondition(Holder<Biome> holder, ResourceKey<Biome> key) {
				return VALID_BIOME.test(holder, key);
			}
		});
	}
}

package folk.sisby.euphonium.helper;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * @version 1.0.0-charm
 */
@SuppressWarnings({"unused"})
public class DimensionHelper {
	private static final Logger LOGGER = LogManager.getLogger();

	public static boolean isOverworld(Level world) {
		return world.dimension() == Level.OVERWORLD;
	}

	public static boolean isNether(Level world) {
		return world.dimension() == Level.NETHER;
	}

	public static boolean isEnd(Level world) {
		return world.dimension() == Level.END;
	}

	public static boolean isDimension(Level world, Identifier dimension) {
		return getDimension(world).equals(dimension);
	}

	public static boolean isDimension(Level world, ResourceKey<Level> key) {
		return world.dimension().equals(key);
	}

	public static Identifier getDimension(Level world) {
		ResourceKey<Level> key = world.dimension();
		return key.identifier();
	}

	@Nullable
	public static ResourceKey<Level> getDimension(Identifier dim) {
		if (Level.OVERWORLD.identifier().equals(dim)) {
			return Level.OVERWORLD;
		} else if (Level.NETHER.identifier().equals(dim)) {
			return Level.NETHER;
		} else if (Level.END.identifier().equals(dim)) {
			return Level.END;
		}

		return null;
	}

	public static void encodeDimension(ResourceKey<Level> worldKey, Consumer<Tag> consumer) {
		DataResult<Tag> result = Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, worldKey);
		result.resultOrPartial(LOGGER::error).ifPresent(consumer);
	}

	public static Optional<ResourceKey<Level>> decodeDimension(Tag nbt) {
		return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, nbt).result();
	}
}

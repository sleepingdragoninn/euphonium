package folk.sisby.euphonium.test;

import folk.sisby.euphonium.EuphoniumClient;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AmbienceClientTest implements FabricClientGameTest {
	private final List<String> failures = new ArrayList<>();

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			context.runOnClient(client -> {
				client.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(1.0);
				client.options.getSoundSourceOptionInstance(SoundSource.AMBIENT).set(1.0);
				EuphoniumClient.CONFIG.biomeAmbience.biomeBlend = 0;
			});
			sp.getServer().runCommand("gamemode spectator @a");
			sp.getServer().runCommand("time set 1000");
			sp.getServer().runCommand("effect give @a minecraft:night_vision infinite 0 true");
			sp.getServer().runCommand("weather clear");
			sp.getServer().runCommand("fill -40 63 -40 40 63 40 grass_block");
			environment(context, sp, "forest", "minecraft:overworld", 65, "forest", "euphonium:biome.forest.day");
			sp.getServer().runCommand("fill -8 -64 -8 8 -54 8 stone");
			sp.getServer().runCommand("fill -5 -63 -5 5 -61 5 air");
			environment(context, sp, "cave", "minecraft:overworld", -63, "forest", "euphonium:world.cave");
			environment(context, sp, "high", "minecraft:overworld", 240, "forest", "euphonium:world.high");
			sp.getServer().runCommand("fill -16 60 -16 16 63 16 water");
			environment(context, sp, "ocean", "minecraft:overworld", 65, "ocean", "euphonium:biome.ocean.day");
			environment(context, sp, "nether", "minecraft:the_nether", 100, "nether_wastes", "minecraft:ambient.nether_wastes.loop");
			context.runOnClient(client -> {
				if (active(client).stream().anyMatch(s -> s.getIdentifier().getNamespace().equals("euphonium"))) {
					failures.add("Nether vanilla control played Euphonium sounds");
				}
			});
		}
		if (!failures.isEmpty()) throw new AssertionError(String.join("; ", failures));
	}

	private void environment(ClientGameTestContext context, TestSingleplayerContext sp, String name, String dimension, int y, String biome, String expected) {
		context.runOnClient(client -> client.getSoundManager().stop());
		sp.getServer().runCommand("execute in " + dimension + " run tp @a 0 " + y + " 0 0 0");
		context.waitFor(client -> client.level != null && client.level.dimension().identifier().toString().equals(dimension) && Math.abs(client.player.getY() - y) < 2);
		sp.getConnection().waitForChunksRender();
		sp.getServer().runCommand("execute in " + dimension + " run fillbiome -16 " + Math.max(-64, y - 4) + " -16 16 " + (y + 4) + " 16 minecraft:" + biome);
		context.waitFor(client -> client.level.getBiome(client.player.blockPosition()).unwrapKey().orElseThrow().identifier().toString().equals("minecraft:" + biome));
		boolean heard = false;
		// Repeated world sounds have a random delay. Observe every tick rather than one snapshot.
		for (int tick = 0; tick < 320; tick++) {
			context.waitTick();
			heard |= context.computeOnClient(client -> active(client).stream().anyMatch(s -> s.getIdentifier().toString().equals(expected) && s.getVolume() > 0));
		}
		if (!heard) failures.add(name + " did not play " + expected);
		EuphoniumClient.LOGGER.info("Ambience test {} expected {} observed {}", name, expected, heard);
		context.takeScreenshot("ambience-" + name);
	}

	@SuppressWarnings("unchecked")
	private static List<SoundInstance> active(Minecraft client) {
		try {
			Field engineField = SoundManager.class.getDeclaredField("soundEngine");
			engineField.setAccessible(true);
			Field soundsField = SoundEngine.class.getDeclaredField("instanceToChannel");
			soundsField.setAccessible(true);
			Map<SoundInstance, ?> sounds = (Map<SoundInstance, ?>) soundsField.get(engineField.get(client.getSoundManager()));
			return sounds.keySet().stream().filter(client.getSoundManager()::isActive).toList();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("Cannot inspect active sounds", e);
		}
	}
}

package com.minecrafttas.tasmod.ktrng.handlers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.apache.logging.log4j.Logger;

import com.google.gson.JsonObject;
import com.minecrafttas.tasmod.events.EventSavestate;
import com.minecrafttas.tasmod.ktrng.builtin.UUIDRNG;
import com.minecrafttas.tasmod.mixin.killtherng.MixinEntity;
import com.minecrafttas.tasmod.savestates.SavestateIndexer.SavestatePaths;
import com.minecrafttas.tasmod.util.JsonUtils;
import com.minecrafttas.tasmod.util.LoggerMarkers;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.MathHelper;

/**
 * <p>Generates and distributes UUIDs deterministically
 * <p>This is necessary since the RNG is deterministic and would result in duplicated UUIDs
 * 
 * @author Scribble
 */
public class UUIDHandler implements EventSavestate.EventServerLoadstatePost, EventSavestate.EventServerSavestate {

	private final Logger logger;
	private UUIDRNG uuidRandom;
	/**
	 * Skips the UUID reverse in {@link #reverseOnce()}.
	 * 
	 * Used when Minecraft generates a new UUID and unnecessarily loads the entity from NBT
	 * @see 
	 */
	private boolean skipReverse;

	public UUIDHandler(Logger logger) {
		this.logger = logger;
	}

	public UUID getNewUUID() {
		UUID uuid = MathHelper.getRandomUUID(uuidRandom);
		logger.debug(LoggerMarkers.KillTheRNG, "Getting UUID {}", uuid);
		return uuid;
	}

	/**
	 * <p>Reverses the seed by one UUID.
	 * 
	 * <p>A new UUID is generated regardless if the UUID is loaded from NBT or not.<br>
	 * Therefore loading a the world would generate UUIDs even if they are not used.
	 * 
	 * <p>To keep the RNG in sync, we reverse the unnecessary UUID, when a UUID is loaded from NBT
	 * @see MixinEntity#inject_readUUID(org.spongepowered.asm.mixin.injection.callback.CallbackInfo)
	 */
	public void reverseOnce() {
		if (skipReverse) {
			skipReverse = false;
			return;
		}

		uuidRandom.advance(-4);
		logger.debug(LoggerMarkers.KillTheRNG, "Reversing UUID to {}", uuidRandom.getSeed());
	}

	public void setSkipReverse(boolean skipReverse) {
		this.skipReverse = skipReverse;
	}

	private void saveUUIDSeed(MinecraftServer server) {
		Path worldTASDir = server.getDataDirectory().toPath().resolve("saves").resolve(server.getFolderName()).resolve("tas");
		try {
			Files.createDirectories(worldTASDir);
		} catch (IOException e) {
			logger.catching(e);
			return;
		}

		Path file = worldTASDir.resolve("uuid.json");

		try {
			Files.deleteIfExists(file);
		} catch (IOException e) {
			logger.catching(e);
		}

		JsonObject out = new JsonObject();
		long seed = uuidRandom.getSeed();
		logger.debug(LoggerMarkers.KillTheRNG, "Storing uuid seed {}", seed);
		out.addProperty("uuidSeed", seed);
		try {
			JsonUtils.saveJson(file, out);
		} catch (IOException e) {
			logger.catching(e);
		}
	}

	private void loadUUIDSeed(MinecraftServer server) {
		Path worldTASDir = server.getDataDirectory().toPath().resolve("saves").resolve(server.getFolderName()).resolve("tas");
		Path file = worldTASDir.resolve("uuid.json");
		if (!Files.exists(file))
			return;

		long seed;
		try {
			JsonObject in = JsonUtils.loadJson(file);
			seed = in.get("uuidSeed").getAsLong();
		} catch (IOException | NumberFormatException e) {
			logger.catching(e);
			return;
		}

		logger.debug(LoggerMarkers.KillTheRNG, "Loading uuid seed {}", seed);
		this.uuidRandom.setSeed(seed);
	}

	public void onServerInit(MinecraftServer server) {
		this.uuidRandom = new UUIDRNG();
		loadUUIDSeed(server);
	}

	public void onServerStop(MinecraftServer server) {
		saveUUIDSeed(server);
	}

	@Override
	public void onServerSavestate(MinecraftServer server, SavestatePaths paths) {
		saveUUIDSeed(server);
	}

	@Override
	public void onServerLoadstatePost(MinecraftServer server, SavestatePaths paths) {
		loadUUIDSeed(server);
	}
}

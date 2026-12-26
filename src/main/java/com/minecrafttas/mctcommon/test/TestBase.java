package com.minecrafttas.mctcommon.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.minecrafttas.mctcommon.events.EventClient.EventPlayerJoinedClientSide;
import com.minecrafttas.mctcommon.events.EventListenerRegistry.EventBase;
import com.minecrafttas.mctcommon.registry.Registerable;
import com.minecrafttas.tasmod.savestates.SavestateIndexer;
import com.minecrafttas.tasmod.util.ClipboardUtil;

import net.lingala.zip4j.ZipFile;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class TestBase implements Registerable, EventBase, EventPlayerJoinedClientSide {

	protected final Logger logger = LogManager.getLogger("TestRunner");

	protected final Path defaultTestWorldFolder;
	protected final Path defaultTestInputFolder;

	protected String currentWorldName;
	protected Path currentWorldPath;

	protected Vec3d startPoint;
	protected Vec2f startRot;

	public TestBase(Path defaultTestWorldFolder, Path defaultTestInputFolder) {
		this.defaultTestWorldFolder = defaultTestWorldFolder;
		this.defaultTestInputFolder = defaultTestInputFolder;
	}

	public void beforeAll() {

	}

	public void beforeEach() {

	}

	public void afterAll() {

	}

	public void afterEach() {

	}

	protected void launchWorld() {
		launchWorld(currentWorldName, currentWorldPath);
	}

	protected void launchWorld(String worldname) {
		launchWorld(worldname, defaultTestWorldFolder.resolve(worldname + ".zip"));
	}

	protected synchronized void launchWorld(String worldname, Path pathToWorldZip) {
		Minecraft mc = Minecraft.getMinecraft();
		currentWorldName = worldname;
		currentWorldPath = pathToWorldZip;

		Path worldInSavesFolder = mc.gameDir.toPath().resolve("saves");

		extractAllZip(pathToWorldZip, worldInSavesFolder);

		mc.addScheduledTask(() -> {
			mc.launchIntegratedServer(worldname, worldname, null);
		});
		try {
			this.wait(TimeUnit.MINUTES.toMillis(1));
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		try {
			Thread.sleep(TimeUnit.SECONDS.toMillis(1));
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		startPoint = mc.player.getPositionVector();
		startRot = mc.player.getPitchYaw();
	}

	@Override
	public void onPlayerJoinedClientSide(EntityPlayerSP player) {
		synchronized (this) {
			notify();
		}
	}

	protected synchronized void quitWorld() {
		Minecraft mc = Minecraft.getMinecraft();
		String worldname = mc.getIntegratedServer().getFolderName();
		mc.addScheduledTask(() -> {
			mc.displayGuiScreen(new GuiIngameMenu());
			mc.world.sendQuittingDisconnectingPacket();
			mc.loadWorld(null);
			mc.displayGuiScreen(new GuiMainMenu());
			synchronized (this) {
				this.notify();
			}
		});
		try {
			this.wait(TimeUnit.SECONDS.toMillis(10));
			Thread.sleep(TimeUnit.SECONDS.toMillis(1));
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		Path worldInSavesFolder = mc.gameDir.toPath().resolve("saves").resolve(worldname);
		SavestateIndexer.deleteFolder(worldInSavesFolder);

		Path savestatesDir = mc.gameDir.toPath().resolve("saves").resolve("savestates");
		SavestateIndexer.deleteFolder(savestatesDir);
	}

	/**
	 * Quits the current world and launches the same one again
	 */
	protected void restartWorld() {
		quitWorld();
		if (currentWorldName != null) {
			launchWorld();
		} else {
			throw new RuntimeException("Trying to restart world but currentWorld is null");
		}
	}

	protected void switchWorld(String name) {
		quitWorld();
		launchWorld(name);
	}

	protected void extractAllZip(Path from, Path to) {
		try (ZipFile zipFile = new ZipFile(from.toFile())) {
			zipFile.extractAll(to.toString());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	protected void extractZip(Path from, Path to) {
		try (ZipFile zipFile = new ZipFile(from.toFile())) {
			zipFile.extractFile(to.getFileName().toString(), to.getParent().toString());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	protected void createZipFromFile(Path outFile) {
		logger.debug("Creating zip file {}", outFile);
		String fileName = FilenameUtils.getBaseName(outFile.toString());
		Path zipFilePath = outFile.getParent().resolve(fileName + ".zip");
		try {
			Files.deleteIfExists(zipFilePath);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		try (ZipFile zipFile = new ZipFile(zipFilePath.toFile())) {
			zipFile.addFile(outFile.toFile());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		try {
			Files.deleteIfExists(outFile);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	protected EntityPlayerSP getSinglePlayer() {
		return Minecraft.getMinecraft().player;
	}

	protected World getWorld() {
		Minecraft mc = Minecraft.getMinecraft();
		return mc.getIntegratedServer().getEntityWorld();
	}

	protected void teleport(double x, double y, double z) {
		teleport(x, y, z, 0, 0);
	}

	protected synchronized void teleport(double x, double y, double z, float yaw, float pitch) {
		logger.info("Teleporting player to {} {} {} {} {}", x, y, z, yaw, pitch);
		Minecraft mc = Minecraft.getMinecraft();
		mc.addScheduledTask(() -> {
			mc.getIntegratedServer().getPlayerList().getPlayers().get(0).connection.setPlayerLocation(x, y, z, yaw, pitch);
			synchronized (this) {
				this.notify();
			}
		});
		try {
			this.wait(TimeUnit.MINUTES.toMillis(1));
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
	}

	protected void teleportToStart() {
		teleport(startPoint.x, startPoint.y, startPoint.z, startRot.y, startRot.x);
	}

	protected void copyPlayerPosToClipboard() {
		Vec3d pos = getPlayerPosition();
		ClipboardUtil.copyToClipboard(String.format("%s, %s, %s", pos.x, pos.y, pos.z));
	}

	protected void copyPlayerPosAndAngleToClipBoard() {
		Vec3d pos = getPlayerPosition();
		Vec3d angle = getPlayerAngle();
		ClipboardUtil.copyToClipboard(String.format("%s, %s, %s, %s, %s, %s", pos.x, pos.y, pos.z, angle.x, angle.y, angle.z));
	}

	protected Vec3d getPlayerPosition() {
		return getSinglePlayer().getPositionVector();
	}

	protected Vec3d getPlayerAngle() {
		return getSinglePlayer().getLookVec();
	}

	protected IBlockState getBlockAt(int x, int y, int z) {
		return getBlockAt(new BlockPos(x, y, z));
	}

	protected IBlockState getBlockAt(BlockPos blockPos) {
		return getWorld().getBlockState(blockPos);
	}

	protected ItemStack getItemStackInSlot(int i) {
		return getSinglePlayer().inventory.getStackInSlot(i);
	}

	protected void clearInventory() {
		getSinglePlayer().inventory.clear();
	}

	protected void setSlot(int i) {
		getSinglePlayer().inventory.currentItem = i;
	}

	protected Entity getEntity(UUID uuid) {
		for (Entity entity : getWorld().loadedEntityList) {
			if (entity.getUniqueID().equals(uuid)) {
				return entity;
			}
		}
		return null;
	}

	@Override
	public String getExtensionName() {
		return this.getClass().getSimpleName();
	}
}

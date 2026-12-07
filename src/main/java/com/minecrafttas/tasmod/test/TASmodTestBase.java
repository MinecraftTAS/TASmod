package com.minecrafttas.tasmod.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import org.apache.commons.io.FilenameUtils;

import com.minecrafttas.mctcommon.test.TestBase;
import com.minecrafttas.tasmod.TASmodClient;
import com.minecrafttas.tasmod.playback.PlaybackControllerClient.TASstate;
import com.minecrafttas.tasmod.util.Component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.TextFormatting;

public abstract class TASmodTestBase extends TestBase {

	public TASmodTestBase() {
		this(Paths.get("../src/test/resources/testrunner/worlds"), Paths.get("../src/test/resources/testrunner/inputs"));
	}

	public TASmodTestBase(Path defaultTestWorldFolder, Path defaultTestInputFolder) {
		super(defaultTestWorldFolder, defaultTestInputFolder);
	}

	protected void recordInputs(String name) {
		recordInputs(defaultTestInputFolder.resolve(name + ".rawmctas"));
	}

	@Override
	public void onPlayerJoinedClientSide(EntityPlayerSP player) {
		if (TASmodClient.rawController.state == TASstate.NONE)
			super.onPlayerJoinedClientSide(player);
	}

	protected synchronized void recordInputs(Path outFile) {
		logger.debug("Starting raw recording");
		Minecraft mc = Minecraft.getMinecraft();
		mc.addScheduledTask(() -> {
			mc.ingameGUI.addChatMessage(ChatType.CHAT, Component.literal("Starting recording").withStyle(TextFormatting.RED).build());
			TASmodClient.rawController.startRecording(outFile, this);
		});
		try {
			this.wait();
			Thread.sleep(TimeUnit.MILLISECONDS.toMillis(100));
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		logger.debug("Starting storing inputs to {}", outFile);
		createZipFromFile(outFile);
	}

	protected void runInputs(String inputFile) {
		runInputs(defaultTestInputFolder.resolve(inputFile + ".zip"));
	}

	protected synchronized void runInputs(Path pathToZip) {
		String fileName = FilenameUtils.getBaseName(pathToZip.toString());
		logger.debug("Starting playing back raw inputs from {}", fileName);
		Path toPath = pathToZip.getParent().resolve(fileName + ".rawmctas");

		extractZip(pathToZip, toPath);

		Minecraft mc = Minecraft.getMinecraft();
		mc.addScheduledTask(() -> {
			TASmodClient.rawController.runRaw(toPath, this);
		});
		try {
			this.wait(TimeUnit.MINUTES.toMillis(1));
			Thread.sleep(TimeUnit.MILLISECONDS.toMillis(100));
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		try {
			Files.deleteIfExists(toPath);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}

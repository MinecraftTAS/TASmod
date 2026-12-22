package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.minecrafttas.mctcommon.test.Favoured;
import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmodClient;
import com.minecrafttas.tasmod.ktrng.builtin.EntityRNG;
import com.minecrafttas.tasmod.ktrng.monitor.KillTheRNGMonitor;

import net.minecraft.entity.monster.EntityCreeper;

@Favoured
public class TestCreeperRNG extends TASmodTestBase {

	@Override
	public void beforeAll() {
	}

	@Override
	public void beforeEach() {
		launchWorld("VoidCreeper");
	}

	@Favoured
	@Test("Test punching the creeper")
	public void testCreeper1() {
		EntityCreeper creeper = (EntityCreeper) getEntity(UUID.fromString("37117df1-ef21-471b-8b9e-211a97f77bde"));
		EntityRNG creeperRNG = (EntityRNG) creeper.getRNG();
		KillTheRNGMonitor monitor = new KillTheRNGMonitor();
		creeperRNG.registerMonitor(monitor);
		runInputs("testCreeper1");

		List<String> log = monitor.check();
		assertTrue(log.isEmpty(), log.stream().collect(Collectors.joining("\n")));
	}

	@Test("Test savestating during explosion")
	public void testCreeperExploding() {
		runInputs("testCreeperExploding");
	}

	@Override
	public void afterEach() {
		quitWorld();
		TASmodClient.controller.clear();
	}

	@Override
	public void afterAll() {
	}
}

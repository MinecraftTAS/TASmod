package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.minecrafttas.mctcommon.events.EventListenerRegistry;
import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.TASmodClient;
import com.minecrafttas.tasmod.ktrng.builtin.EntityRNG;
import com.minecrafttas.tasmod.ktrng.monitor.KillTheRNGMonitor;

import net.minecraft.entity.monster.EntityCreeper;

public class TestCreeperRNG extends TASmodTestBase {

	@Override
	public void beforeAll() {
		System.setProperty("tasmod.log.level", "debug");
		System.setProperty("tasmod.marker.killtherng", "ACCEPT");
		System.setProperty("tasmod.marker.savestate", "ACCEPT");
	}

	@Override
	public void beforeEach() {
		TASmod.globalRandomness.setSeed(0);
		launchWorld("VoidCreeper");
	}

	@Test("Test punching the creeper")
	public void testCreeper1() {

		KillTheRNGMonitor monitor = new KillTheRNGMonitor(monitorSetup -> {
			EntityCreeper creeper = (EntityCreeper) getEntity(UUID.fromString("37117df1-ef21-471b-8b9e-211a97f77bde"));
			EntityRNG creeperRNG = (EntityRNG) creeper.getRNG();
			creeperRNG.registerMonitor(monitorSetup);
		});
		EventListenerRegistry.register(monitor);
		runInputs("testCreeper1");

		List<String> log = monitor.check();
		assertTrue(log.isEmpty(), log.stream().collect(Collectors.joining("\n")));
		EventListenerRegistry.unregister(monitor);
	}

	@Test("Test savestating during explosion")
	public void testCreeperExploding() {
		KillTheRNGMonitor monitor = new KillTheRNGMonitor(monitorSetup -> {
			EntityCreeper creeper = (EntityCreeper) getEntity(UUID.fromString("37117df1-ef21-471b-8b9e-211a97f77bde"));
			EntityRNG creeperRNG = (EntityRNG) creeper.getRNG();
			creeperRNG.registerMonitor(monitorSetup);
		});
		EventListenerRegistry.register(monitor);
		runInputs("testCreeperExploding");

		List<String> log = monitor.check();
		assertTrue(log.isEmpty(), log.stream().collect(Collectors.joining("\n")));
		EventListenerRegistry.unregister(monitor);
	}

	@Test("Test fullrecord/fullplay")
	public void testCreeperFullplay() {
		KillTheRNGMonitor monitor = new KillTheRNGMonitor(monitorSetup -> {
			EntityCreeper creeper = (EntityCreeper) getEntity(UUID.fromString("37117df1-ef21-471b-8b9e-211a97f77bde"));
			EntityRNG creeperRNG = (EntityRNG) creeper.getRNG();
			creeperRNG.registerMonitor(monitorSetup);
		});
		EventListenerRegistry.register(monitor);
		runInputs("testCreeperFullplay");

		List<String> log = monitor.check();
		assertTrue(log.isEmpty(), log.stream().collect(Collectors.joining("\n")));
		EventListenerRegistry.unregister(monitor);
	}

	@Override
	public void afterEach() {
		quitWorld();
		TASmodClient.controller.clear();
	}

	@Override
	public void afterAll() {
		System.setProperty("tasmod.log.level", "debug");
		System.setProperty("tasmod.marker.killtherng", "DENY");
		System.setProperty("tasmod.marker.savestate", "DENY");
	}
}

package com.minecrafttas.tasmod.test;

import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmodClient;

public class TestCreeperRNG extends TASmodTestBase {

	@Override
	public void beforeAll() {
		System.setProperty("tasmod.killtherng.trace", "true");
	}

	@Override
	public void beforeEach() {
		launchWorld("VoidCreeper");
	}

	@Test("Test punching the creeper")
	public void testCreeper1() {
		runInputs("testCreeper1");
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
		System.setProperty("tasmod.killtherng.trace", "false");
	}
}

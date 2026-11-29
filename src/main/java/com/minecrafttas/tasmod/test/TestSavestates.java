package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minecrafttas.mctcommon.test.Test;

import net.minecraft.util.math.Vec3d;

public class TestSavestates extends TASmodTestBase {

	@Override
	public void beforeAll() {
		launchWorld("Void");
	}

	@Override
	public void beforeEach() {
		teleportToStart();
	}

	@Test("Tests saving and loading a savestate")
	public void testSavestates() {
		runInputs("testSavestates");
		Vec3d expectedPos = new Vec3d(-4.650044474892461, 4.0, 7.96122898646405);
		Vec3d actualPos = getPlayerPosition();
		assertEquals(expectedPos, actualPos, "The position is different");
		Vec3d expectedAngle = new Vec3d(-0.9187611937522888, -0.3946968615055084, 0.004756639711558819);
		Vec3d actualAngle = getPlayerAngle();
		assertEquals(expectedAngle, actualAngle, "The camera angle is different");
	}

	@Override
	public void afterAll() {
		quitWorld();
	}
}

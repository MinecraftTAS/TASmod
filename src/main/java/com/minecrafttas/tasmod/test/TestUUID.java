package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;

import com.minecrafttas.mctcommon.test.Favoured;
import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmod;

import net.minecraft.entity.monster.EntityCreeper;

@Favoured
public class TestUUID extends TASmodTestBase {

	@Override
	public void beforeEach() {
		launchWorld("Void");
	}

	@Test("Test UUID of entity spawned with a spawn egg")
	public void testUUIDSpawnEgg() {
		TASmod.globalRandomness.setSeed(0);
		runInputs("testUUIDSpawnEgg");
		List<EntityCreeper> creeperList = TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true);
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected = UUID.fromString("c9065ee3-b615-48ca-b51b-549da789df9d");
		UUID actual = creeperList.get(0).getUniqueID();
		assertEquals(expected, actual);
	}

	@Test("Leaving and joining the world if uuids continue")
	public void testUUIDRejoinWorld() {
		TASmod.globalRandomness.setSeed(1);
		runInputs("testUUIDRejoinWorld");
		List<EntityCreeper> creeperList = TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true);
//		ClipboardUtil.copyToClipboard(creeperList.get(1).getUniqueID().toString());
		UUID expected = UUID.fromString("d777338b-c019-44e0-b117-36c586cf4a6b");
		UUID actual = creeperList.get(0).getUniqueID();
		assertEquals(expected, actual);
	}

	@Override
	public void afterEach() {
		quitWorld();
	}

	@Override
	public void afterAll() {
	}
}

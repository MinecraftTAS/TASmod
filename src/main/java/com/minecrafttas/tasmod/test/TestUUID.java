package com.minecrafttas.tasmod.test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import com.minecrafttas.mctcommon.test.Test;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.ktrng.lists.SortedEntityList;

import net.minecraft.entity.monster.EntityCreeper;

public class TestUUID extends TASmodTestBase {

	@Override
	public void beforeEach() {
		TASmod.globalRandomness.setSeed(0);
		launchWorld("Void");
	}

	@Test("Test UUID of entity spawned with a spawn egg")
	public void testUUIDSpawnEgg() {
		runInputs("testUUIDSpawnEgg");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected = UUID.fromString("00000000-0040-442d-8aa8-544e2d3873c4");
		UUID actual = creeperList.get(0).getUniqueID();
		assertEquals(expected, actual);
	}

	@Test("Test UUID of multiple entities spawned with a spawn egg")
	public void testUUIDSpawnEggMultiple() {
		runInputs("testUUIDSpawnEggMultiple");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected1 = UUID.fromString("00000000-0040-442d-8aa8-544e2d3873c4");
		UUID actual1 = creeperList.get(0).getUniqueID();
		assertEquals(expected1, actual1, "First entity is incorrect");

		UUID expected2 = UUID.fromString("5d5692ac-1761-4168-97a0-d1927cba449a");
		UUID actual2 = creeperList.get(1).getUniqueID();
		assertEquals(expected2, actual2, "Second entity is incorrect");

		UUID expected3 = UUID.fromString("86d91b38-7455-4fb5-bbb1-94f1d4cf89e2");
		UUID actual3 = creeperList.get(2).getUniqueID();
		assertEquals(expected3, actual3, "Third entity is incorrect");

		UUID expected4 = UUID.fromString("ee85f452-916c-4ad3-8e5c-32bb0d035201");
		UUID actual4 = creeperList.get(3).getUniqueID();
		assertEquals(expected4, actual4, "Fourth entity is incorrect");
	}

	@Test("Leaving and joining the world, check if uuids continue")
	public void testUUIDRejoinWorld() {
		runInputs("testUUIDRejoinWorld");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(1).getUniqueID().toString());
		UUID expected = UUID.fromString("5d5692ac-1761-4168-97a0-d1927cba449a");
		UUID actual = creeperList.get(1).getUniqueID();
		assertEquals(expected, actual);
	}

	@Test("Saving and loading a savestate, check if uuids continue")
	public void testUUIDSavestate() {
		runInputs("testUUIDSavestate");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(1).getUniqueID().toString());
		UUID expected = UUID.fromString("5d5692ac-1761-4168-97a0-d1927cba449a");
		UUID actual = creeperList.get(1).getUniqueID();
		assertEquals(expected, actual);
	}

	@Test("Spawn via command")
	public void testUUIDCommand() {
		runInputs("testUUIDCommand");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected = UUID.fromString("00000000-0040-442d-8aa8-544e2d3873c4");
		UUID actual = creeperList.get(0).getUniqueID();
		assertEquals(expected, actual);
	}

	@Test("Spawn via command")
	public void testUUIDCommandMultiple() {
		runInputs("testUUIDCommandMultiple");
		SortedEntityList creeperList = new SortedEntityList();
		creeperList.addAll(TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true));
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected1 = UUID.fromString("00000000-0040-442d-8aa8-544e2d3873c4");
		UUID actual1 = creeperList.get(0).getUniqueID();
		assertEquals(expected1, actual1, "First entity is incorrect");

		UUID expected2 = UUID.fromString("5d5692ac-1761-4168-97a0-d1927cba449a");
		UUID actual2 = creeperList.get(1).getUniqueID();
		assertEquals(expected2, actual2, "Second entity is incorrect");

		UUID expected3 = UUID.fromString("86d91b38-7455-4fb5-bbb1-94f1d4cf89e2");
		UUID actual3 = creeperList.get(2).getUniqueID();
		assertEquals(expected3, actual3, "Third entity is incorrect");

		UUID expected4 = UUID.fromString("ee85f452-916c-4ad3-8e5c-32bb0d035201");
		UUID actual4 = creeperList.get(3).getUniqueID();
		assertEquals(expected4, actual4, "Fourth entity is incorrect");
	}

	@Override
	public void afterEach() {
		quitWorld();
	}
}

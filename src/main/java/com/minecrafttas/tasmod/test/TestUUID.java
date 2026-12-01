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
	public void beforeAll() {
		launchWorld("Void");
	}

	@Override
	public void beforeEach() {
		teleportToStart();
	}

	@Favoured
	@Test("Test UUID of entity spawned with a spawn egg")
	public void testUUIDSpawnEgg() {
		TASmod.globalRandomness.setSeed(0);
		runInputs("testUUIDSpawnEgg");
		List<EntityCreeper> creeperList = TASmod.getServerInstance().worlds[0].getEntities(EntityCreeper.class, (entity) -> true);
//		ClipboardUtil.copyToClipboard(creeperList.get(0).getUniqueID().toString());
		UUID expected = UUID.fromString("06d59297-bbda-4755-b473-80c63e4ad5fe");
		UUID actual = creeperList.get(0).getUniqueID();
		//76f4fcc8-0deb-4971-9c9d-901f16c89a7c
		assertEquals(expected, actual);
	}

	@Override
	public void afterAll() {
		quitWorld();
	}
}

package com.minecrafttas.tasmod.ktrng.lists;

import com.google.common.collect.ComparisonChain;
import com.minecrafttas.tasmod.util.SortedList;

import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.world.chunk.Chunk;

public class SortedChunkMapList extends SortedList<PlayerChunkMapEntry> {

	public SortedChunkMapList() {

		super((playerChunkMapEntry, playerChunkMapEntry2) -> {
			if (playerChunkMapEntry == null || playerChunkMapEntry == null)
				return 0;

			Chunk chunk1 = playerChunkMapEntry.getChunk();
			Chunk chunk2 = playerChunkMapEntry2.getChunk();

			if (chunk1 == null || chunk2 == null)
				return 0;

			//@formatter:off
				return ComparisonChain.start()
						.compare(playerChunkMapEntry.getChunk().x, playerChunkMapEntry2.getChunk().x)
						.compare(playerChunkMapEntry.getChunk().z, playerChunkMapEntry2.getChunk().z)
						.result();
			//@formatter:on
		});
	}

}

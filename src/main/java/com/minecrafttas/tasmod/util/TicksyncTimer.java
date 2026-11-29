package com.minecrafttas.tasmod.util;

import com.minecrafttas.tasmod.TASmodClient;
import com.minecrafttas.tasmod.ticksync.TickSyncClient;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

/**
 * <p>Rewrites updateTimer, to add a tickratechanger and apply ticksync.
 * <p>Dynamically speeds up or slows down the tickrate depending on the time between {@link TickSyncClient TickSync} packages.
 * @author Pancake
 */
public class TicksyncTimer extends Timer {

	/**
	 * System time the last time a tick has run and ticksync has triggered
	 */
	private long timeAtLastTick;
	/**
	 * The tick length in the last tick
	 */
	private float lastTickLength;

	/**
	 * "How many full ticks have turned over since the last call to updateTimer(), capped at 10."
	 */
	public int fakeElapsedTicks;
	/**
	 * "How much time has elapsed since the last tick, in ticks, for use by display rendering routines (range: 0.0 - 1.0)."
	 */
	public float fakeRenderPartialTicks;
	/**
	 * "How much time has elapsed since the last tick, in ticks (range: 0.0 - 1.0)."
	 */
	public float fakeElapsedPartialTicks;
	/**
	 * "The time reported by the system clock at the last sync, in milliseconds"
	 */
	public long fakeLastSyncSysClock;
	/**
	 * "The Length of a single tick in milliseconds. Calculated as 1000/tps. At a default 20 TPS, tickLength is 50 ms"
	 */
	public float fakeTickLength;

	public TicksyncTimer(float initialTickrate) {
		super(initialTickrate);
	}

	/**
	 * <p>Overwrites {@link Timer#updateTimer()} in a way,<br>
	 * so that the tickrate matches the tickrate of the server.
	 * 
	 * <p>It does this by removing {@link Timer#tickLength} from the equasion.<br>
	 * Takes the time between incoming packets from {@link TickSyncClient#onClientPacket(com.minecrafttas.mctcommon.networking.interfaces.PacketID, java.nio.ByteBuffer, String) TickSyncClient.onClientPacket()}
	 * and calculates the tickrate dynamically.
	 * 
	 * <p>If no packet is present, it stops the client.<br>
	 * This can happen when:
	 * <ol>
	 * <li>The packet did not reach it's destination</li>
	 * <li>The tickrate on the server is 0</li>
	 * <li>The server is lagging and unable to send packets</li>
	 * <li>Another player is taking too long to send a packet</li>
	 * </ol>
	 * 
	 * @param ci
	 */
	@Override
	public void updateTimer() {
		/* 
		 * Run overriden updateTimer method
		 * 
		 * Only runs when there is a connection to the custom networking server and the player is in a world
		 */
		if (TASmodClient.client != null && !TASmodClient.client.isClosed() && Minecraft.getMinecraft().world != null) {

			long currentTime = Minecraft.getSystemTime();	// The current system time as of calling this method
			/*
			 * The length of the tick in milliseconds.
			 * Set to 50 in vanilla, but in this instance,
			 * it is set to the duration of when Ticksync.shouldTick was true
			 */
			float tickLength = lastTickLength;

			this.elapsedTicks = 0; // Prevent the client from ticking

			/*
			 * Ticksync block.
			 * Allows the client to run for 1 tick if TickSyncClient.shouldTick is true
			 */
			if (TickSyncClient.shouldTick.compareAndSet(true, false)) {

				this.elapsedTicks++;	// Allow the client to tick once
				tickLength = currentTime - timeAtLastTick;	// Check the time between ticks
				if (TASmodClient.tickratechanger.advanceTick) {
					tickLength = TASmodClient.tickratechanger.millisecondsPerTick;	// Keep the lastTick duration steady during tickadvance, since it grows larger the longer you wait in tickrate 0
				}
				timeAtLastTick = currentTime;
				this.renderPartialTicks = 0;	// Reset render partial ticks after a new tick
			}

			/*
			 * Vanilla calculation from updateTimer,
			 * with added interpolation calculation
			 */
			this.elapsedPartialTicks = (currentTime - this.lastSyncSysClock) / tickLength;	// Use the calculated tickLength instead of the vanill tickLength
			float newRenderPartialTicks = this.renderPartialTicks;
			newRenderPartialTicks += this.elapsedPartialTicks;
			newRenderPartialTicks -= (int) this.renderPartialTicks;

			if (newRenderPartialTicks > this.renderPartialTicks) {	// Fixes stuttering when the renderPartialTicks stay the same during tickrate 0
				this.renderPartialTicks = newRenderPartialTicks;
			}

			this.lastSyncSysClock = currentTime;	// Update vanilla variable
			lastTickLength = tickLength;	// Update last tick length
			if (TASmodClient.tickratechanger.isZero())
				updateFakeTicks();
			else
				updateFakeTicksFromReal();
		}
		// Run vanilla updateTimer
		else {
			this.timeAtLastTick = Minecraft.getSystemTime();
			TickSyncClient.shouldTick.set(true);	// Client should always tick, when in the main menu
			super.updateTimer();
			updateFakeTicksFromReal();
		}
	}

	private void updateFakeTicks() {
		long l = Minecraft.getSystemTime();
		this.fakeElapsedPartialTicks = (float) (l - this.fakeLastSyncSysClock) / this.fakeTickLength;
		this.fakeLastSyncSysClock = l;
		this.fakeRenderPartialTicks = this.fakeRenderPartialTicks + this.fakeElapsedPartialTicks;
		this.fakeElapsedTicks = (int) this.fakeRenderPartialTicks;
		this.fakeRenderPartialTicks = this.fakeRenderPartialTicks - this.fakeElapsedTicks;
	}

	private void updateFakeTicksFromReal() {
		this.fakeElapsedPartialTicks = elapsedPartialTicks;
		this.fakeRenderPartialTicks = renderPartialTicks;
		this.fakeElapsedTicks = elapsedTicks;
		this.fakeLastSyncSysClock = lastSyncSysClock;
		this.fakeTickLength = tickLength;
	}
}

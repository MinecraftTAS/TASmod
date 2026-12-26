package com.minecrafttas.tasmod.ktrng.monitor;

import java.util.LinkedList;
import java.util.List;

import com.minecrafttas.mctcommon.events.EventServer;
import com.minecrafttas.tasmod.events.EventPlaybackServer;
import com.minecrafttas.tasmod.events.EventSavestate;
import com.minecrafttas.tasmod.ktrng.RandomBase.RNGSide;
import com.minecrafttas.tasmod.playback.PlaybackControllerClient.TASstate;
import com.minecrafttas.tasmod.savestates.SavestateIndexer.SavestatePaths;

import net.minecraft.server.MinecraftServer;

public class KillTheRNGMonitor implements EventPlaybackServer.EventControllerStateChange, EventPlaybackServer.EventRecordClear, EventServer.EventServerTick, EventServer.EventServerInit, EventSavestate.EventServerLoadstatePost, RNGMonitor {

	private List<List<RNGCall>> recordedCallList = new LinkedList<>();
	private List<List<RNGCall>> playbackCallList = new LinkedList<>();

	private TASstate state = TASstate.NONE;

	private List<RNGCall> currentQueue;

	private final MonitorSetup setup;

	public KillTheRNGMonitor(MonitorSetup setup) {
		this.setup = setup;
		setup.create(this);
	}

	@Override
	public void onControllerStateChange(TASstate newstate, TASstate oldstate) {
		this.currentQueue = new LinkedList<>();
		this.state = newstate;
	}

	@Override
	public void onRecordingClear() {
		recordedCallList.clear();
	}

	@Override
	public void onRNGCall(RNGSide side, String eventType, long seed, String value, String rngClass) {
		if (state != TASstate.NONE) {
			StackTraceElement callingPoint = getCalledRandom();
			onRNGCall(new RNGCall(side, eventType, seed, value, rngClass, callingPoint));
		}
	}

	public void onRNGCall(RNGCall call) {
		if (state != TASstate.NONE) {
			currentQueue.add(call);
		}
	}

	@Override
	public void onServerTick(MinecraftServer server) {
		if (state == TASstate.RECORDING)
			recordedCallList.add(new LinkedList<>(currentQueue));
		if (state == TASstate.PLAYBACK)
			playbackCallList.add(new LinkedList<>(currentQueue));
	}

	public List<String> check() {
		List<String> errorLog = new LinkedList<>();
		if (recordedCallList.size() + 1 != playbackCallList.size())
			errorLog.add(String.format("Call List size mismatch. Recorded Ticks: %s, Played Back Ticks: %s", recordedCallList.size(), playbackCallList.size()));
		for (int i = 0; i < recordedCallList.size(); i++) {
			List<RNGCall> recordedCalls = recordedCallList.get(i);
			List<RNGCall> playbackCalls = playbackCallList.get(i);

			if (recordedCalls.size() != playbackCalls.size())
				errorLog.add(String.format("Size mismatch in tick %s. Recorded Calls %s, Played Back Calls %s", i, recordedCalls.size(), playbackCalls.size()));

			for (int j = 0; j < recordedCalls.size(); j++) {
				RNGCall recordedCall = recordedCalls.get(j);
				RNGCall playbackCall = playbackCalls.get(j);

				if (!recordedCall.equals(playbackCall))
					errorLog.add(String.format("Tick:%s Call:%s\n%s\n%s\n", i, j, recordedCall, playbackCall));
			}
		}
		return errorLog;
	}

	@Override
	public void onServerLoadstatePost(MinecraftServer server, SavestatePaths paths) {
		setup.create(this);
	}

	@Override
	public void onServerInit(MinecraftServer server) {
		setup.create(this);
	}

	public static class RNGCall {
		RNGSide side;
		String eventType;
		long seed;
		String value;
		String rngClass;
		StackTraceElement callingPoint;

		public RNGCall(RNGSide side, String eventType, long seed, String value, String rngClass, StackTraceElement callingPoint) {
			this.side = side;
			this.eventType = eventType;
			this.seed = seed;
			this.value = value;
			this.rngClass = rngClass;
			this.callingPoint = callingPoint;
		}

		@Override
		public boolean equals(Object obj) {
			if (obj instanceof RNGCall) {
				RNGCall other = (RNGCall) obj;
				//@formatter:off
				return this.side == other.side && 
						this.eventType.endsWith(other.eventType) &&
						this.seed == other.seed && 
						this.value.equals(other.value) &&
						this.rngClass.equals(other.rngClass) &&
						this.callingPoint.equals(other.callingPoint);
				//@formatter:on
			}
			return super.equals(obj);
		}

		@Override
		public String toString() {
			return String.format("%s %s %s %s %s %s", side, eventType, seed, value, rngClass, callingPoint);
		}
	}

	protected StackTraceElement getCalledRandom() {
		StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
		for (int i = 0; i < stackTrace.length; i++) {
			StackTraceElement trace = stackTrace[i];
			if (trace.getClassName().equals("com.minecrafttas.tasmod.ktrng.RandomBase"))
				return stackTrace[i + 1];
		}
		return null;
	}

	@FunctionalInterface
	public interface MonitorSetup {
		public void create(KillTheRNGMonitor monitor);
	}
}

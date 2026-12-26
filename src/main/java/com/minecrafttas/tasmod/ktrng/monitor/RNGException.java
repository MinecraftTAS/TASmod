package com.minecrafttas.tasmod.ktrng.monitor;

import com.minecrafttas.tasmod.ktrng.monitor.KillTheRNGMonitor.RNGCall;

public class RNGException extends RuntimeException {
	public RNGException() {
		super();
	}

	public RNGException(String msg, Object... args) {
		super(String.format(msg, args));
	}

	public RNGException(Throwable t, String msg) {
		super(msg, t);
	}

	public RNGException(RNGCall call, String msg, Object... obj) {
		super(String.format(msg, obj) + "\n"
				+ printCall(call));
	}

	public RNGException(RNGCall call, RNGCall recordedCall, String msg, Object... obj) {
		super(String.format(msg, obj) + "\n"
				+ printCall(call)
				+ printCall(recordedCall));
	}

	private static String printCall(RNGCall call) {
		return String.format("%s %s %s %s %s", call.eventType, call.seed, call.value, call.rngClass, call.side) + "\n";
	}
}

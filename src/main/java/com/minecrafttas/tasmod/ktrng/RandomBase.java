package com.minecrafttas.tasmod.ktrng;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.minecrafttas.mctcommon.registry.Registerable;
import com.minecrafttas.tasmod.TASmod;
import com.minecrafttas.tasmod.ktrng.monitor.RNGMonitor;

import kaptainwutax.seedutils.lcg.LCG;
import kaptainwutax.seedutils.rand.JRand;

/**
 * Base RNG class extending the {@link Random} class, but designed to be easily modifyable and monitorable.
 * 
 * @author Scribble
 */
public abstract class RandomBase extends Random implements Registerable {

	protected RNGSide side;
	protected long initialSeed;
	protected JRand jrand;

	protected List<RNGMonitor> rngMonitors = new ArrayList<>();

	public RandomBase() {
		super(TASmod.globalRandomness.getCurrentSeed());
		initialSeed = TASmod.globalRandomness.getCurrentSeed();
		jrand = new JRand(initialSeed, false);
	}

	public RandomBase(long seed) {
		super(seed);
		this.initialSeed = seed;
		jrand = new JRand(seed, false);
	}

	@Override
	public void setSeed(long seedIn) {
		super.setSeed(seedIn);
		if (jrand != null) {
			jrand.setSeed(seedIn, false);
		}
	}

	public long getSeed() {
		return jrand.getSeed();
	}

	@Override
	public long nextLong() {
		long seedstored = getSeed();
		long value = jrand.nextLong();
		monitor("nextLong()", seedstored, Long.toString(value));
		return value;
	}

	@Override
	public double nextDouble() {
		long seedstored = getSeed();
		double value = jrand.nextDouble();
		monitor("nextDouble()", seedstored, Double.toString(value));
		return value;
	}

	@Override
	public boolean nextBoolean() {
		long seedstored = getSeed();
		boolean value = jrand.nextBoolean();
		monitor("nextBoolean()", seedstored, Boolean.toString(value));
		return value;
	}

	@Override
	public int nextInt() {
		long seedstored = getSeed();
		int value = jrand.nextInt();
		monitor("nextInt()", seedstored, Integer.toString(value));
		return value;
	}

	@Override
	public int nextInt(int bound) {
		long seedstored = getSeed();
		int value = jrand.nextInt(bound);
		monitor(String.format("nextInt(%s)", bound), seedstored, Integer.toString(value));
		return value;
	}

	@Override
	public float nextFloat() {
		long seedstored = getSeed();
		float value = jrand.nextFloat();
		monitor("nextFloat", seedstored, Float.toString(value));
		return value;
	}

	@Override
	public double nextGaussian() {
		long seedstored = getSeed();
		double value = jrand.nextGaussian();
		monitor("nextGaussian", seedstored, Double.toString(value));
		return value;
	}

	public void advance() {
		advance(1);
	}

	public void advance(long i) {
		jrand.advance(i);
	}

	public long distance(RandomBase random) {
		return RandomBase.distance(this.getSeed(), random.getSeed());
	}

	public long distance(long seed) {
		return RandomBase.distance(this.getSeed(), seed);
	}

	public static long distance(RandomBase random1, RandomBase random2) {
		return RandomBase.distance(random1.getSeed(), random2.getSeed());
	}

	public static long distance(long seed, long seed2) {
		return LCG.JAVA.distance(seed, seed2);
	}

	@Override
	public String toString() {
		return Long.toString(getSeed());
	}

	public void monitor(String eventType, long seed, String value) {
		for (RNGMonitor rngMonitor : rngMonitors) {
			rngMonitor.onRNGCall(side, eventType, seed, value, getExtensionName());
		}
	}

	public void registerMonitor(RNGMonitor monitor) {
		this.rngMonitors.add(monitor);
	}

	public long getInitialSeed() {
		return initialSeed;
	}

	public enum RNGSide {
		Server,
		Client
	}
}

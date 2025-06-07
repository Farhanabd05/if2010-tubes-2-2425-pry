package com.labpro.util;

public class Clock {
	private static long startTime;

	public static void start() {
		startTime = System.currentTimeMillis();
	}

	public static long elapsed() {
		return System.currentTimeMillis() - startTime;
	}

	public static String elapsedFormatted() {
		long elapsed = elapsed();
		long seconds = (elapsed / 1000) % 60;
		long minutes = (elapsed / (1000 * 60)) % 60;
		long hours = (elapsed / (1000 * 60 * 60)) % 24;
		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}
}

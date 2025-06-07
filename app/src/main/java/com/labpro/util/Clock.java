package com.labpro.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Clock {
	private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

	// Returns the current time formatted as HH:mm:ss
	public static String elapsedFormatted() {
		LocalDateTime now = LocalDateTime.now();
		return formatter.format(now);
	}
}
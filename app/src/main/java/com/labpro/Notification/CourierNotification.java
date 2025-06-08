package com.labpro.Notification;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CourierNotification {
	private final int courierId;
	private final String message;
	private final LocalDateTime timestamp;
	private final int shipmentId;
	private boolean hasBeenSeen = false;

	public CourierNotification(int courierId, int shipmentId, String message) {
		this.courierId = courierId;
		this.shipmentId = shipmentId;
		this.message = message;
		this.timestamp = LocalDateTime.now();
	}

	public int getCourierId() {
		return courierId;
	}

	public String getMessage() {
		return message;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public int shipmentId() {
		return shipmentId;
	}

	public boolean hasBeenSeen() {
		return hasBeenSeen;
	}

	public void markAsSeen() {
		this.hasBeenSeen = true;
	}

	public String getFormattedTimestamp() {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		return timestamp.format(formatter);
	}
}
// NotificationService.java
package com.labpro.Notification;

import com.labpro.Logistic.Shipment;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {
	private static final List<ShipmentUpdateListener> listeners = new ArrayList<>();

	public static void addListener(ShipmentUpdateListener l) {
		listeners.add(l);
	}
	public static void removeListener(ShipmentUpdateListener l) {
		listeners.remove(l);
	}

	/**  fire to all registered listeners  **/
	public static void notifyShipmentUpdated(Shipment s) {
		for (ShipmentUpdateListener l : listeners) {
			l.onShipmentUpdated(s);
		}
	}
}

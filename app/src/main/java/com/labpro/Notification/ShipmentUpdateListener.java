package com.labpro.Notification;// ShipmentUpdateListener.java

import com.labpro.Logistic.Shipment;

public interface ShipmentUpdateListener {
	void onShipmentUpdated(Shipment shipment);
}
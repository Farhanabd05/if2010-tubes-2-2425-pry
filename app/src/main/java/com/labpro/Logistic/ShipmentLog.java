package com.labpro.Logistic;
import com.labpro.Logistic.enums.ShipmentStatus;
import java.time.LocalDateTime;
public class ShipmentLog{
    private LocalDateTime timestamp;
    private ShipmentStatus oldShipmentStatus;
    private ShipmentStatus newShipmentStatus;
    private String msg;
    // constructor
    public ShipmentLog(ShipmentStatus oldShipmentStatus, ShipmentStatus newShipmentStatus, String msg) {
        this.timestamp = LocalDateTime.now();
        this.setOldShipmentStatus(oldShipmentStatus);
        this.setNewShipmentStatus(newShipmentStatus);
        this.setMsg(msg);
    }

    // contructor with timestamp
    public ShipmentLog(LocalDateTime timestamp, ShipmentStatus oldShipmentStatus, ShipmentStatus newShipmentStatus, String msg) {
        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
        this.timestamp = timestamp;
        this.setOldShipmentStatus(oldShipmentStatus);
        this.setNewShipmentStatus(newShipmentStatus);
        this.setMsg(msg);
    }

    // getter
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public ShipmentStatus getOldShipmentStatus() {
        return oldShipmentStatus;
    }   
    public ShipmentStatus getNewShipmentStatus() {
        return newShipmentStatus;
    }
    public String getMsg() {
        return msg;
    }
    // setter
    public void setOldShipmentStatus(ShipmentStatus oldShipmentStatus) {
        if (oldShipmentStatus == null) {
            throw new IllegalArgumentException("Old shipment status cannot be null");
        }
        this.oldShipmentStatus = oldShipmentStatus;
    }
    public void setNewShipmentStatus(ShipmentStatus newShipmentStatus) {
        if (newShipmentStatus == null) {
            throw new IllegalArgumentException("New shipment status cannot be null");
        }
        this.newShipmentStatus = newShipmentStatus;
    }
    public void setMsg(String msg) {
        if (msg == null || msg.isEmpty()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }
        this.msg = msg;
    }
    @Override
    public String toString() {
        // ANSI color codes
        String RESET = "\u001B[0m"; String BOLD = "\u001B[1m"; String CYAN = "\u001B[36m";String GREEN = "\u001B[32m"; String YELLOW = "\u001B[33m"; String RED = "\u001B[31m";
        if (oldShipmentStatus == newShipmentStatus){
            return BOLD + CYAN + "ShipmentLog{" + RESET +
                    "\n  " + YELLOW + "timestamp=" + RESET + CYAN + timestamp + RESET +
                    "\n  " + YELLOW + "shipmentStatus=" + RESET + GREEN + newShipmentStatus + RESET +
                    "\n  " + YELLOW + "msg='" + RESET + GREEN + msg + RESET + "'" +
                    "\n" + BOLD + CYAN + '}' + RESET;
        }
        return BOLD + CYAN + "ShipmentLog{" + RESET +
                "\n  " + YELLOW + "timestamp=" + RESET + CYAN + timestamp + RESET +
                "\n  " + YELLOW + "oldShipmentStatus=" + RESET + RED + oldShipmentStatus + RESET +
                "\n  " + YELLOW + "newShipmentStatus=" + RESET + GREEN + newShipmentStatus + RESET +
                "\n  " + YELLOW + "msg='" + RESET + GREEN + msg + RESET + "'" +
                "\n" + BOLD + CYAN + '}' + RESET;
    }
}

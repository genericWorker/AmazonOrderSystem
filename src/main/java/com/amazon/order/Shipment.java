package com.amazon.order;

import java.time.LocalDateTime;
import java.util.Date;

public class Shipment {
    public enum ShipmentSpeed { ONE_DAY, TWO_DAY, STANDARD }
    public enum Status { PENDING, SHIPPED, DELIVERED }

    private String trackingNumber;
    private String carrier; // e.g., "UPS", "FedEx"
    private ShipmentSpeed speed;


    public String getDeliveryMessage() {
        return deliveryMessage;
    }

    private String deliveryMessage;

    public void setStatus(Status status) {
        this.status = status;
    }

    private Status status;

    public LocalDateTime getShipmentDate() {
        return shipmentDate;
    }

    public LocalDateTime getExpectedArrival() {
        return expectedArrival;
    }

    public void setExpectedArrival(LocalDateTime newDate) {
        this.expectedArrival = newDate;
    }


    private LocalDateTime shipmentDate;
    private LocalDateTime expectedArrival;

    public void setDeliveryDate(LocalDateTime deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public void setShipmentDate(LocalDateTime shipmentDate) {
        this.shipmentDate = shipmentDate;
    }

    public void setDeliveryMessage(String deliveryMessage) {
        this.deliveryMessage = deliveryMessage;
    }

    public LocalDateTime getDeliveryDate() {
        return deliveryDate;
    }

    private LocalDateTime deliveryDate;

    public Shipment(String trackingNumber, String carrier, ShipmentSpeed speed, LocalDateTime expectedArrival)  {
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.speed = speed;
        this.status = Status.PENDING;
        this.shipmentDate = LocalDateTime.now();
        this.expectedArrival = expectedArrival;
    }

    public String getTrackingNumber() { return trackingNumber; }
    public String getCarrier() { return carrier; }
    public ShipmentSpeed getSpeed() { return speed; }
    public Status getStatus() { return status; }
}
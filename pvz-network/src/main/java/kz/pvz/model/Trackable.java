package kz.pvz.model;

public interface Trackable {
    String getTrackingNumber();
    String getPickupCode();
    ParcelStatus getStatus();
}

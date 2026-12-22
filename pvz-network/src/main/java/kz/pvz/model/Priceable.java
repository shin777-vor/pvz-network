package kz.pvz.model;

public interface Priceable {
    double calculateDeliveryFee();
    double calculateStorageFee();
    double calculateTotalFee();
    int getFreeStorageDays();
}

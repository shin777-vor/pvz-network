package kz.pvz.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StandardParcel extends Parcel {
    public StandardParcel(int id, String trackingNumber, String pickupCode, String description,
                          double weightKg, double declaredValueKzt, ParcelStatus status,
                          int clientId, int pickupPointId, LocalDate arrivedAt,
                          int storageDays, LocalDateTime createdAt) {
        super(id, trackingNumber, pickupCode, description, weightKg, declaredValueKzt,
                status, clientId, pickupPointId, arrivedAt, storageDays, createdAt);
    }

    @Override public ParcelType getType() { return ParcelType.STANDARD; }
    @Override public int getFreeStorageDays() { return 5; }
    @Override public double getDailyStorageRate() { return 100.0; }
    @Override public double calculateDeliveryFee() { return 600.0 + getWeightKg() * 120.0; }
}

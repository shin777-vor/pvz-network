package kz.pvz.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class OversizedParcel extends Parcel {
    public OversizedParcel(int id, String trackingNumber, String pickupCode, String description,
                           double weightKg, double declaredValueKzt, ParcelStatus status,
                           int clientId, int pickupPointId, LocalDate arrivedAt,
                           int storageDays, LocalDateTime createdAt) {
        super(id, trackingNumber, pickupCode, description, weightKg, declaredValueKzt,
                status, clientId, pickupPointId, arrivedAt, storageDays, createdAt);
    }

    @Override public ParcelType getType() { return ParcelType.OVERSIZED; }
    @Override public int getFreeStorageDays() { return 4; }
    @Override public double getDailyStorageRate() { return 350.0; }
    @Override public double calculateDeliveryFee() { return 1800.0 + getWeightKg() * 300.0; }
}

package kz.pvz.factory;

import kz.pvz.model.ExpressParcel;
import kz.pvz.model.OversizedParcel;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.model.StandardParcel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ParcelFactory {
    private ParcelFactory() {
    }

    public static Parcel create(ParcelType type, int id, String trackingNumber, String pickupCode,
                                String description, double weightKg, double declaredValueKzt,
                                ParcelStatus status, int clientId, int pickupPointId,
                                LocalDate arrivedAt, int storageDays, LocalDateTime createdAt) {
        return switch (type) {
            case EXPRESS -> new ExpressParcel(id, trackingNumber, pickupCode, description, weightKg,
                    declaredValueKzt, status, clientId, pickupPointId, arrivedAt, storageDays, createdAt);
            case OVERSIZED -> new OversizedParcel(id, trackingNumber, pickupCode, description, weightKg,
                    declaredValueKzt, status, clientId, pickupPointId, arrivedAt, storageDays, createdAt);
            case STANDARD -> new StandardParcel(id, trackingNumber, pickupCode, description, weightKg,
                    declaredValueKzt, status, clientId, pickupPointId, arrivedAt, storageDays, createdAt);
        };
    }

    public static Parcel createNew(ParcelType type, String trackingNumber, String pickupCode,
                                   String description, double weightKg, double declaredValueKzt,
                                   ParcelStatus status, int clientId, int pickupPointId,
                                   LocalDate arrivedAt, int storageDays) {
        return create(type, 0, trackingNumber, pickupCode, description, weightKg, declaredValueKzt,
                status, clientId, pickupPointId, arrivedAt, storageDays, LocalDateTime.now());
    }
}

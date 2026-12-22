package kz.pvz.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public abstract class Parcel implements Priceable, Trackable {
    private int id;
    private final String trackingNumber;
    private final String pickupCode;
    private final String description;
    private final double weightKg;
    private final double declaredValueKzt;
    private final ParcelStatus status;
    private final int clientId;
    private final int pickupPointId;
    private final LocalDate arrivedAt;
    private final int storageDays;
    private final LocalDateTime createdAt;

    private Client client;
    private PickupPoint pickupPoint;

    private List<ParcelEvent> history = List.of();

    protected Parcel(int id, String trackingNumber, String pickupCode, String description,
                     double weightKg, double declaredValueKzt, ParcelStatus status,
                     int clientId, int pickupPointId, LocalDate arrivedAt,
                     int storageDays, LocalDateTime createdAt) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.pickupCode = pickupCode;
        this.description = description;
        this.weightKg = weightKg;
        this.declaredValueKzt = declaredValueKzt;
        this.status = status;
        this.clientId = clientId;
        this.pickupPointId = pickupPointId;
        this.arrivedAt = arrivedAt;
        this.storageDays = storageDays;
        this.createdAt = createdAt;
    }

    public abstract ParcelType getType();
    public abstract double getDailyStorageRate();

    public int getOverdueDays() {
        return Math.max(0, getStorageDays() - getFreeStorageDays());
    }

    @Override
    public double calculateStorageFee() {
        return getOverdueDays() * getDailyStorageRate();
    }

    @Override
    public double calculateTotalFee() {
        return calculateDeliveryFee() + calculateStorageFee();
    }

    public void setHistory(List<ParcelEvent> events) {
        history = List.copyOf(events);
    }

    public List<ParcelEvent> getHistory() {
        return history;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    @Override public String getTrackingNumber() { return trackingNumber; }
    @Override public String getPickupCode() { return pickupCode; }
    public String getDescription() { return description; }
    public double getWeightKg() { return weightKg; }
    public double getDeclaredValueKzt() { return declaredValueKzt; }
    @Override public ParcelStatus getStatus() { return status; }
    public int getClientId() { return clientId; }
    public int getPickupPointId() { return pickupPointId; }
    public LocalDate getArrivedAt() { return arrivedAt; }
    public int getStorageDays() {
        // У закрытой посылки остаётся число дней на момент выдачи или возврата.
        if (status == ParcelStatus.READY && arrivedAt != null) {
            return Math.max(0, (int) java.time.temporal.ChronoUnit.DAYS.between(arrivedAt, LocalDate.now()));
        }
        return storageDays;
    }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public PickupPoint getPickupPoint() { return pickupPoint; }
    public void setPickupPoint(PickupPoint pickupPoint) { this.pickupPoint = pickupPoint; }
}

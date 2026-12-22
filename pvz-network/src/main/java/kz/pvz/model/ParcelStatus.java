package kz.pvz.model;

public enum ParcelStatus {
    IN_TRANSIT("В пути"),
    READY("Готова к выдаче"),
    ISSUED("Выдана"),
    RETURNED("Возврат");

    private final String displayName;

    ParcelStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ParcelStatus fromDbValue(String value) {
        if (value == null || value.isBlank()) {
            return IN_TRANSIT;
        }
        return ParcelStatus.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}

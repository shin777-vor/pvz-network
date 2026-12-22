package kz.pvz.model;

public enum ParcelType {
    STANDARD("Обычная"),
    EXPRESS("Экспресс"),
    OVERSIZED("Крупногабаритная");

    private final String displayName;

    ParcelType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ParcelType fromDbValue(String value) {
        if (value == null || value.isBlank()) {
            return STANDARD;
        }
        return ParcelType.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}

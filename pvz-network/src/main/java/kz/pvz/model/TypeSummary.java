package kz.pvz.model;

public class TypeSummary {
    private final ParcelType type;
    private final int count;
    private final double averageWeightKg;
    private final double totalFeeKzt;

    public TypeSummary(ParcelType type, int count, double averageWeightKg, double totalFeeKzt) {
        this.type = type;
        this.count = count;
        this.averageWeightKg = averageWeightKg;
        this.totalFeeKzt = totalFeeKzt;
    }

    public ParcelType getType() { return type; }
    public int getCount() { return count; }
    public double getAverageWeightKg() { return averageWeightKg; }
    public double getTotalFeeKzt() { return totalFeeKzt; }
}

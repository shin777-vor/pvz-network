package kz.pvz.model;

public class PickupPointSummary {
    private final String code;
    private final String name;
    private final String city;
    private final int totalCount;
    private final int readyCount;
    private final int issuedCount;
    private final double totalFeeKzt;
    private final double loadPercent;

    public PickupPointSummary(String code, String name, String city, int totalCount,
                              int readyCount, int issuedCount, double totalFeeKzt, double loadPercent) {
        this.code = code;
        this.name = name;
        this.city = city;
        this.totalCount = totalCount;
        this.readyCount = readyCount;
        this.issuedCount = issuedCount;
        this.totalFeeKzt = totalFeeKzt;
        this.loadPercent = loadPercent;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public int getTotalCount() { return totalCount; }
    public int getReadyCount() { return readyCount; }
    public int getIssuedCount() { return issuedCount; }
    public double getTotalFeeKzt() { return totalFeeKzt; }
    public double getLoadPercent() { return loadPercent; }
}

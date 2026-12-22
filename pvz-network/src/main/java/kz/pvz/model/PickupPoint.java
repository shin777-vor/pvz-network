package kz.pvz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PickupPoint {
    private int id;
    private String code;
    private String name;
    private String city;
    private String address;
    private String phone;
    private final int capacity;
    private final boolean active;

    private final List<Parcel> parcels = new ArrayList<>();

    public PickupPoint(int id, String code, String name, String city, String address,
                       String phone, int capacity, boolean active) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.city = city;
        this.address = address;
        this.phone = phone;
        this.capacity = capacity;
        this.active = active;
    }

    public PickupPoint(String code, String name, String city, String address,
                       String phone, int capacity, boolean active) {
        this(0, code, name, city, address, phone, capacity, active);
    }

    public void addParcel(Parcel parcel) {
        if (parcel != null && !parcels.contains(parcel)) {
            parcels.add(parcel);
        }
    }

    public void clearParcels() {
        parcels.clear();
    }

    public List<Parcel> getParcels() {
        return Collections.unmodifiableList(parcels);
    }

    public int getStoredCount() {
        int count = 0;
        for (Parcel parcel : parcels) {
            if (parcel.getStatus() == ParcelStatus.READY) {
                count++;
            }
        }
        return count;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getCapacity() { return capacity; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return code + " — " + name + " (" + city + ")";
    }
}

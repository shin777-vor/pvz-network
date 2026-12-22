package kz.pvz.model;

import java.time.LocalDateTime;

public class ParcelEvent {
    private final int id;
    private final int parcelId;
    private final String eventStatus;
    private final String note;
    private final LocalDateTime eventTime;

    public ParcelEvent(int id, int parcelId, String eventStatus, String note, LocalDateTime eventTime) {
        this.id = id;
        this.parcelId = parcelId;
        this.eventStatus = eventStatus;
        this.note = note;
        this.eventTime = eventTime;
    }

    public int getId() { return id; }
    public int getParcelId() { return parcelId; }
    public String getEventStatus() { return eventStatus; }
    public String getNote() { return note; }
    public LocalDateTime getEventTime() { return eventTime; }
}

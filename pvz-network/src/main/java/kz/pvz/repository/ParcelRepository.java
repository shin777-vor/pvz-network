package kz.pvz.repository;

import kz.pvz.exception.DataAccessException;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelEvent;
import kz.pvz.model.ParcelStatus;

import java.util.List;

public interface ParcelRepository {
    List<Parcel> findAll() throws DataAccessException;
    Parcel save(Parcel parcel) throws DataAccessException;
    void update(Parcel parcel) throws DataAccessException;
    void updateStatusWithEvent(Parcel parcel, ParcelStatus status, String eventNote)
            throws DataAccessException;
    void deleteById(int id) throws DataAccessException;
    List<ParcelEvent> findEventsByParcelId(int parcelId) throws DataAccessException;
}

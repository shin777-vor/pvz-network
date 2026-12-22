package kz.pvz.repository;

import kz.pvz.exception.DataAccessException;
import kz.pvz.model.PickupPoint;

import java.util.List;

public interface PickupPointRepository {
    List<PickupPoint> findAll() throws DataAccessException;
    PickupPoint save(PickupPoint point) throws DataAccessException;
    void update(PickupPoint point) throws DataAccessException;
    void deleteById(int id) throws DataAccessException;
}

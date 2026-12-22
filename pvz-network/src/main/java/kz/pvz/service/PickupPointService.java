package kz.pvz.service;

import kz.pvz.exception.DataAccessException;
import kz.pvz.exception.ValidationException;
import kz.pvz.model.PickupPoint;
import kz.pvz.repository.PickupPointRepository;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class PickupPointService {
    private final PickupPointRepository repository;

    public PickupPointService(PickupPointRepository repository) {
        this.repository = repository;
    }

    public PickupPoint create(PickupPoint point) throws ValidationException, DataAccessException {
        normalize(point);
        InputValidator.validatePickupPoint(point);
        return repository.save(point);
    }

    public void update(PickupPoint point) throws ValidationException, DataAccessException {
        normalize(point);
        InputValidator.validatePickupPoint(point);
        repository.update(point);
    }

    public void delete(int id) throws DataAccessException {
        repository.deleteById(id);
    }

    public Set<String> extractCities(List<PickupPoint> points) {
        Set<String> cities = new TreeSet<>();
        for (PickupPoint point : points) {
            if (point.getCity() != null && !point.getCity().isBlank()) {
                cities.add(point.getCity().trim());
            }
        }
        return cities;
    }

    private void normalize(PickupPoint point) {
        if (point == null) {
            return;
        }
        if (point.getCode() != null) { point.setCode(point.getCode().trim().toUpperCase()); }
        if (point.getName() != null) { point.setName(point.getName().trim()); }
        if (point.getCity() != null) { point.setCity(point.getCity().trim()); }
        if (point.getAddress() != null) { point.setAddress(point.getAddress().trim()); }
        if (point.getPhone() != null) { point.setPhone(point.getPhone().trim()); }
    }
}

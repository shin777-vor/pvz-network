package kz.pvz.service;

import kz.pvz.exception.DataAccessException;
import kz.pvz.exception.ValidationException;
import kz.pvz.model.Client;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelEvent;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.model.PickupPoint;
import kz.pvz.repository.ClientRepository;
import kz.pvz.repository.ParcelRepository;
import kz.pvz.repository.PickupPointRepository;

import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ParcelService {
    private final ParcelRepository parcelRepository;
    private final PickupPointRepository pickupPointRepository;
    private final ClientRepository clientRepository;

    public ParcelService(ParcelRepository parcelRepository,
                         PickupPointRepository pickupPointRepository,
                         ClientRepository clientRepository) {
        this.parcelRepository = parcelRepository;
        this.pickupPointRepository = pickupPointRepository;
        this.clientRepository = clientRepository;
    }

    public NetworkData loadNetworkData() throws DataAccessException {
        List<PickupPoint> points = pickupPointRepository.findAll();
        List<Client> clients = clientRepository.findAll();
        List<Parcel> parcels = parcelRepository.findAll();

        Map<Integer, PickupPoint> pointMap = new HashMap<>();
        for (PickupPoint point : points) {
            point.clearParcels();
            pointMap.put(point.getId(), point);
        }

        Map<Integer, Client> clientMap = new HashMap<>();
        for (Client client : clients) {
            clientMap.put(client.getId(), client);
        }

        for (Parcel parcel : parcels) {
            Client client = clientMap.get(parcel.getClientId());
            PickupPoint point = pointMap.get(parcel.getPickupPointId());
            parcel.setClient(client);
            parcel.setPickupPoint(point);
            if (point != null) {
                point.addParcel(parcel);
            }
        }

        return new NetworkData(points, clients, parcels);
    }

    public void save(Parcel parcel) throws ValidationException, DataAccessException {
        InputValidator.validateParcel(parcel);
        if (parcel.getStatus() == ParcelStatus.IN_TRANSIT
                && (parcel.getArrivedAt() != null || parcel.getStorageDays() != 0)) {
            throw new ValidationException("Посылка в пути ещё не поступила на хранение.");
        }
        if (parcel.getId() == 0) {
            if (parcel.getStatus() != ParcelStatus.IN_TRANSIT) {
                throw new ValidationException("Новая посылка должна быть в пути.");
            }
            parcelRepository.save(parcel);
        } else {
            if (parcel.getStatus() == ParcelStatus.ISSUED || parcel.getStatus() == ParcelStatus.RETURNED) {
                throw new ValidationException("Завершённую посылку нельзя редактировать.");
            }
            parcelRepository.update(parcel);
        }
    }

    public void markReady(Parcel parcel) throws ValidationException, DataAccessException {
        if (parcel.getStatus() != ParcelStatus.IN_TRANSIT) {
            throw new ValidationException("Принять можно только посылку в пути.");
        }
        parcelRepository.updateStatusWithEvent(parcel, ParcelStatus.READY, "Посылка принята в ПВЗ");
    }

    public void issueParcel(Parcel parcel, String enteredCode) throws ValidationException, DataAccessException {
        if (parcel.getStatus() != ParcelStatus.READY) {
            throw new ValidationException("Выдать можно только посылку, принятую в ПВЗ.");
        }
        if (enteredCode == null || !parcel.getPickupCode().equals(enteredCode.strip())) {
            throw new ValidationException("Неверный код выдачи. Повторите попытку.");
        }
        parcelRepository.updateStatusWithEvent(parcel, ParcelStatus.ISSUED, "Посылка выдана клиенту по коду");
    }

    public void returnParcel(Parcel parcel) throws ValidationException, DataAccessException {
        if (parcel.getStatus() != ParcelStatus.READY) {
            throw new ValidationException("Вернуть можно только посылку, принятую в ПВЗ.");
        }
        parcelRepository.updateStatusWithEvent(parcel, ParcelStatus.RETURNED, "Оформлен возврат отправителю");
    }

    public void deleteParcel(int id) throws DataAccessException {
        parcelRepository.deleteById(id);
    }

    public List<ParcelEvent> getHistory(int parcelId) throws DataAccessException {
        return parcelRepository.findEventsByParcelId(parcelId);
    }

    public List<Parcel> filterParcels(List<Parcel> all, String query, ParcelStatus statusFilter,
                                      ParcelType typeFilter, Integer pickupPointId) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Parcel> filtered = new ArrayList<>();
        for (Parcel parcel : all) {
            if (statusFilter != null && parcel.getStatus() != statusFilter) {
                continue;
            }
            if (typeFilter != null && parcel.getType() != typeFilter) {
                continue;
            }
            if (pickupPointId != null && parcel.getPickupPointId() != pickupPointId) {
                continue;
            }
            if (!q.isEmpty() && !matchesQuery(parcel, q)) {
                continue;
            }
            filtered.add(parcel);
        }
        return filtered;
    }

    public String suggestTrackingNumber(List<Parcel> existing) {
        int year = Year.now().getValue();
        int maxSeq = 0;
        String prefix = "KZ-" + year + "-";
        for (Parcel parcel : existing) {
            String tracking = parcel.getTrackingNumber();
            if (tracking != null && tracking.startsWith(prefix)) {
                try {
                    maxSeq = Math.max(maxSeq, Integer.parseInt(tracking.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%04d", prefix, maxSeq + 1);
    }

    public String suggestPickupCode() {
        int part1 = ThreadLocalRandom.current().nextInt(100, 1000);
        int part2 = ThreadLocalRandom.current().nextInt(100, 1000);
        return part1 + "-" + part2;
    }

    private boolean matchesQuery(Parcel parcel, String q) {
        if (contains(parcel.getTrackingNumber(), q)
                || contains(parcel.getPickupCode(), q)
                || contains(parcel.getDescription(), q)) {
            return true;
        }
        if (parcel.getClient() != null && contains(parcel.getClient().getFullName(), q)) {
            return true;
        }
        return parcel.getPickupPoint() != null
                && (contains(parcel.getPickupPoint().getCode(), q)
                || contains(parcel.getPickupPoint().getName(), q));
    }

    private boolean contains(String text, String lowerQuery) {
        return text != null && text.toLowerCase().contains(lowerQuery);
    }

    public record NetworkData(List<PickupPoint> pickupPoints, List<Client> clients, List<Parcel> parcels) {}
}

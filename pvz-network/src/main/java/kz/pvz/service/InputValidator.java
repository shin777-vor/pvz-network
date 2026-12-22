package kz.pvz.service;

import kz.pvz.exception.ValidationException;
import kz.pvz.model.Client;
import kz.pvz.model.Parcel;
import kz.pvz.model.PickupPoint;

public final class InputValidator {
    private InputValidator() {
    }

    public static void validatePickupPoint(PickupPoint point) throws ValidationException {
        if (point == null) {
            throw new ValidationException("Данные ПВЗ не заполнены.");
        }
        requireText(point.getCode(), "Укажите код ПВЗ (например, ALM-03).");
        requireText(point.getName(), "Укажите название ПВЗ.");
        requireText(point.getCity(), "Укажите город.");
        requireText(point.getAddress(), "Укажите адрес ПВЗ.");
        validatePhone(point.getPhone());
        if (point.getCapacity() <= 0 || point.getCapacity() > 5000) {
            throw new ValidationException("Вместимость должна быть от 1 до 5000 ячеек.");
        }
    }

    public static void validateClient(Client client) throws ValidationException {
        if (client == null) {
            throw new ValidationException("Данные клиента не заполнены.");
        }
        requireText(client.getFullName(), "Укажите ФИО клиента.");
        validatePhone(client.getPhone());
        String email = client.getEmail();
        if (email != null && !email.isBlank() && !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new ValidationException("Некорректный формат email.");
        }
    }

    public static void validateParcel(Parcel parcel) throws ValidationException {
        if (parcel == null) {
            throw new ValidationException("Данные посылки не заполнены.");
        }
        requireText(parcel.getTrackingNumber(), "Укажите трек-номер.");
        requireText(parcel.getPickupCode(), "Укажите код выдачи.");
        requireText(parcel.getDescription(), "Укажите описание посылки.");
        if (!Double.isFinite(parcel.getWeightKg()) || parcel.getWeightKg() <= 0 || parcel.getWeightKg() > 500) {
            throw new ValidationException("Вес должен быть больше 0 и не превышать 500 кг.");
        }
        if (!Double.isFinite(parcel.getDeclaredValueKzt()) || parcel.getDeclaredValueKzt() < 0
                || parcel.getDeclaredValueKzt() > 9_999_999_999.99) {
            throw new ValidationException("Укажите ценность от 0 до 9 999 999 999,99 тг.");
        }
        if (parcel.getTrackingNumber().length() > 30 || parcel.getPickupCode().length() > 10
                || parcel.getDescription().length() > 200) {
            throw new ValidationException("Максимальная длина трек-номера — 30, кода — 10, описания — 200 символов.");
        }
        if (parcel.getArrivedAt() != null && parcel.getArrivedAt().isAfter(java.time.LocalDate.now())) {
            throw new ValidationException("Дата поступления не может быть в будущем.");
        }
        if (parcel.getClientId() <= 0) {
            throw new ValidationException("Выберите клиента.");
        }
        if (parcel.getPickupPointId() <= 0) {
            throw new ValidationException("Выберите пункт выдачи.");
        }
    }

    private static void validatePhone(String phone) throws ValidationException {
        if (phone == null || phone.length() > 30 || !phone.replaceAll("[ ()-]", "").matches("[+]?[0-9]{7,15}")) {
            throw new ValidationException("Укажите телефон из 7–15 цифр. Допустимы плюс, скобки, пробелы и дефисы.");
        }
    }

    private static void requireText(String value, String message) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(message);
        }
    }
}

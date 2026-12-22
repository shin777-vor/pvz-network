package kz.pvz;

import kz.pvz.exception.ValidationException;
import kz.pvz.factory.ParcelFactory;
import kz.pvz.model.*;
import kz.pvz.service.InputValidator;
import kz.pvz.service.ReportService;
import kz.pvz.ui.UiTheme;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParcelTest {
    private Parcel parcel(ParcelType type, ParcelStatus status, int days) {
        return ParcelFactory.createNew(type, "TEST", "111-222", "Товар", 2, 100,
                status, 1, 1, LocalDate.now().minusDays(days), 1);
    }

    @Test
    void tariffsIncludeOnlyExtraDays() {
        assertEquals(840, parcel(ParcelType.STANDARD, ParcelStatus.READY, 5).calculateTotalFee());
        assertEquals(940, parcel(ParcelType.STANDARD, ParcelStatus.READY, 6).calculateTotalFee());
        assertEquals(2040, parcel(ParcelType.EXPRESS, ParcelStatus.READY, 5).calculateTotalFee());
        assertEquals(2750, parcel(ParcelType.OVERSIZED, ParcelStatus.READY, 5).calculateTotalFee());
    }

    @Test
    void closedParcelsStopAccruingStorageCharges() {
        for (ParcelStatus status : List.of(ParcelStatus.ISSUED, ParcelStatus.RETURNED)) {
            Parcel closed = parcel(ParcelType.STANDARD, status, 25);
            assertEquals(1, closed.getStorageDays());
            assertEquals(0, closed.calculateStorageFee());
        }
    }

    @Test
    void validNumbersRoundTripWithoutLosingCents() {
        assertEquals(12.34, UiTheme.parseDecimal("12,34"));
        assertEquals("1 200.75 тг", UiTheme.formatKzt(1200.75));
        for (String text : List.of("NaN", "Infinity", "0.001", "три")) {
            assertThrows(NumberFormatException.class, () -> UiTheme.parseDecimal(text));
        }
    }

    @Test
    void invalidInputIsRejected() {
        assertThrows(ValidationException.class, () -> InputValidator.validateClient(new Client("А", "abc", null)));
        assertThrows(ValidationException.class, () -> InputValidator.validateClient(new Client("А", "1234567", "a@.")));
        assertThrows(ValidationException.class, () -> InputValidator.validateParcel(
                parcel(ParcelType.STANDARD, ParcelStatus.READY, -1)));
    }

    @Test
    void summaryCountsStoredParcelsAndPreservesCsvFields(@TempDir Path directory) throws Exception {
        PickupPoint point = new PickupPoint("А1", "ПВЗ; \"Центр\"", "Алматы", "Абая", "1234567", 4, true);
        point.addParcel(parcel(ParcelType.STANDARD, ParcelStatus.READY, 1));
        point.addParcel(parcel(ParcelType.EXPRESS, ParcelStatus.ISSUED, 3));
        ReportService service = new ReportService();
        var rows = service.buildPickupPointSummaries(List.of(point));
        assertEquals(25, rows.get(0).getLoadPercent());
        assertEquals(1, rows.get(0).getIssuedCount());
        var path = directory.resolve("сводка.csv");
        service.exportSummaryCsv(path.toFile(), rows, service.buildTypeSummaries(point.getParcels()));
        assertTrue(Files.readString(path).contains("\"ПВЗ; \"\"Центр\"\"\""));
    }
}

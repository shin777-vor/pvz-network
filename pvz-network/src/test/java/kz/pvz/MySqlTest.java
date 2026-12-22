package kz.pvz;

import kz.pvz.config.DatabaseConnection;
import kz.pvz.exception.DataAccessException;
import kz.pvz.exception.ValidationException;
import kz.pvz.factory.ParcelFactory;
import kz.pvz.model.*;
import kz.pvz.repository.jdbc.*;
import kz.pvz.service.ParcelService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "PVZ_TEST_PASSWORD", matches = ".+")
class MySqlTest {
    private final DatabaseConnection db = new DatabaseConnection(
            "jdbc:mysql://localhost:3307/pvz_test?serverTimezone=Asia/Almaty",
            System.getenv().getOrDefault("PVZ_TEST_USER", "pvz_app"), System.getenv("PVZ_TEST_PASSWORD"));
    private final JdbcPickupPointRepository points = new JdbcPickupPointRepository(db);
    private final JdbcClientRepository clients = new JdbcClientRepository(db);
    private final JdbcParcelRepository parcels = new JdbcParcelRepository(db);
    private final ParcelService service = new ParcelService(parcels, points, clients);
    private final String ref = "TEST-" + UUID.randomUUID().toString().substring(0, 8);
    private PickupPoint point;
    private Client client;

    @BeforeEach
    void createFixtures() throws Exception {
        point = points.save(new PickupPoint(ref, "Тест", "Астана", "Абая", "1234567", 1, true));
        client = clients.save(new Client("Тест", ref, null));
    }

    @AfterEach
    void cleanup() throws Exception {
        if (point != null) {
            for (Parcel p : parcels.findAll()) {
                if (p.getPickupPointId() == point.getId()) parcels.deleteById(p.getId());
            }
            points.deleteById(point.getId());
        }
        if (client != null) clients.deleteById(client.getId());
    }

    private Parcel create(String suffix) throws Exception {
        Parcel p = ParcelFactory.createNew(ParcelType.STANDARD, ref + suffix, "120-341",
                "Проверка", 1.5, 500, ParcelStatus.IN_TRANSIT, client.getId(), point.getId(), null, 0);
        service.save(p);
        return p;
    }

    private Parcel reload(Parcel p) throws Exception {
        return parcels.findAll().stream().filter(row -> row.getId() == p.getId()).findFirst().orElseThrow();
    }

    @Test
    void onlyReadyParcelCanBeIssuedOnceWithCorrectCode() throws Exception {
        Parcel p = create("A");
        assertThrows(ValidationException.class, () -> service.issueParcel(p, "120-341"));
        service.markReady(p);
        Parcel ready = reload(p);
        assertThrows(ValidationException.class, () -> service.issueParcel(ready, "000-000"));
        service.issueParcel(ready, "120-341");
        assertThrows(DataAccessException.class, () -> service.issueParcel(ready, "120-341"));
        assertThrows(DataAccessException.class, () -> service.save(p));
        assertEquals(ParcelStatus.ISSUED, reload(p).getStatus());
        assertEquals(3, service.getHistory(p.getId()).size());
    }

    @Test
    void fullAndInactivePointsRejectParcelsAndReturnReleasesSpace() throws Exception {
        Parcel first = create("A");
        Parcel second = create("B");
        service.markReady(first);
        assertThrows(DataAccessException.class, () -> service.markReady(second));
        service.returnParcel(reload(first));
        assertThrows(ValidationException.class, () -> service.markReady(reload(first)));
        points.update(new PickupPoint(point.getId(), ref, "Тест", "Астана", "Абая", "1234567", 1, false));
        assertThrows(DataAccessException.class, () -> service.markReady(second));
        points.update(point);
        service.markReady(second);
        assertEquals(ParcelStatus.READY, reload(second).getStatus());
    }

    @Test
    void rejectedEventRollsBackStatus() throws Exception {
        Parcel p = create("A");
        assertThrows(DataAccessException.class, () -> parcels.updateStatusWithEvent(p, ParcelStatus.READY, null));
        assertEquals(ParcelStatus.IN_TRANSIT, reload(p).getStatus());
        assertEquals(1, service.getHistory(p.getId()).size());
    }

    @Test
    void duplicatesAndLinkedRecordsAreProtected() throws Exception {
        Parcel p = create("A");
        assertThrows(DataAccessException.class, () -> create("A"));
        assertThrows(DataAccessException.class, () -> clients.deleteById(client.getId()));
        assertThrows(DataAccessException.class, () -> points.deleteById(point.getId()));
        service.deleteParcel(p.getId());
        assertTrue(service.getHistory(p.getId()).isEmpty());
    }
}

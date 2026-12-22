package kz.pvz.repository.jdbc;

import kz.pvz.config.DatabaseConnection;
import kz.pvz.exception.DataAccessException;
import kz.pvz.factory.ParcelFactory;
import kz.pvz.model.Parcel;
import kz.pvz.model.ParcelEvent;
import kz.pvz.model.ParcelStatus;
import kz.pvz.model.ParcelType;
import kz.pvz.repository.ParcelRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcParcelRepository implements ParcelRepository {
    private final DatabaseConnection db;

    public JdbcParcelRepository(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public List<Parcel> findAll() throws DataAccessException {
        String sql = "SELECT id, tracking_number, pickup_code, parcel_type, description, weight_kg, "
                + "declared_value_kzt, status, client_id, pickup_point_id, arrived_at, storage_days, "
                + "created_at FROM parcels ORDER BY id DESC";
        List<Parcel> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка загрузки списка посылок.", e);
        }
    }

    @Override
    public Parcel save(Parcel parcel) throws DataAccessException {
        String insertParcel = "INSERT INTO parcels (tracking_number, pickup_code, parcel_type, description, "
                + "weight_kg, declared_value_kzt, status, client_id, pickup_point_id, arrived_at, "
                + "storage_days, fee_kzt) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = conn.prepareStatement(insertParcel, Statement.RETURN_GENERATED_KEYS)) {
                    fillParcelStatement(ps, parcel);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Нет идентификатора посылки");
                        id = keys.getInt(1);
                    }
                }
                insertEvent(conn, id, parcel.getStatus(), "Посылка добавлена в систему");
                conn.commit();
                parcel.setId(id);
                return parcel;
            } catch (SQLException e) {
                rollbackQuietly(conn, e);
                if (e.getErrorCode() == 1062) {
                    throw new DataAccessException(
                            "Посылка с трек-номером «" + parcel.getTrackingNumber() + "» уже существует.", e);
                }
                throw new DataAccessException("Не удалось сохранить посылку.", e);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка соединения с БД при сохранении посылки.", e);
        }
    }

    @Override
    public void update(Parcel parcel) throws DataAccessException {
        String sql = """
                UPDATE parcels SET tracking_number=?, pickup_code=?, parcel_type=?, description=?,
                       weight_kg=?, declared_value_kzt=?, client_id=?, pickup_point_id=?, fee_kzt=?
                WHERE id=? AND status=? AND status IN ('IN_TRANSIT','READY')
                  AND (status='IN_TRANSIT' OR (pickup_point_id=? AND client_id=? AND pickup_code=?))
                """;
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, parcel.getTrackingNumber());
            ps.setString(2, parcel.getPickupCode());
            ps.setString(3, parcel.getType().name());
            ps.setString(4, parcel.getDescription());
            ps.setDouble(5, parcel.getWeightKg());
            ps.setDouble(6, parcel.getDeclaredValueKzt());
            ps.setInt(7, parcel.getClientId());
            ps.setInt(8, parcel.getPickupPointId());
            ps.setDouble(9, parcel.calculateTotalFee());
            ps.setInt(10, parcel.getId());
            ps.setString(11, parcel.getStatus().name());
            ps.setInt(12, parcel.getPickupPointId());
            ps.setInt(13, parcel.getClientId());
            ps.setString(14, parcel.getPickupCode());
            if (ps.executeUpdate() != 1) throw new DataAccessException("Данные посылки изменились. Обновите список.");
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DataAccessException("Этот трек-номер уже используется.", e);
            }
            throw new DataAccessException("Не удалось обновить данные посылки.", e);
        }
    }

    @Override
    public void updateStatusWithEvent(Parcel parcel, ParcelStatus status, String note) throws DataAccessException {
        String update = """
                UPDATE parcels SET status=?, arrived_at=?, storage_days=?, fee_kzt=?
                WHERE id=? AND status=? AND pickup_point_id=? AND CAST(pickup_code AS BINARY)=?
                """;
        boolean accepting = status == ParcelStatus.READY;
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (accepting) checkCapacity(conn, parcel.getPickupPointId());
                try (PreparedStatement ps = conn.prepareStatement(update)) {
                    ps.setString(1, status.name());
                    ps.setDate(2, Date.valueOf(accepting ? LocalDate.now() : parcel.getArrivedAt()));
                    ps.setInt(3, accepting ? 0 : parcel.getStorageDays());
                    ps.setDouble(4, parcel.calculateTotalFee());
                    ps.setInt(5, parcel.getId());
                    ps.setString(6, parcel.getStatus().name());
                    ps.setInt(7, parcel.getPickupPointId());
                    ps.setString(8, parcel.getPickupCode());
                    if (ps.executeUpdate() != 1) {
                        throw new DataAccessException("Посылка уже обработана или изменена. Обновите список.");
                    }
                }
                insertEvent(conn, parcel.getId(), status, note);
                conn.commit();
            } catch (SQLException | DataAccessException e) {
                rollbackQuietly(conn, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить статус посылки.", e);
        }
    }

    private void insertEvent(Connection conn, int id, ParcelStatus status, String note) throws SQLException {
        String sql = "INSERT INTO parcel_events (parcel_id, event_status, note) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, status.getDisplayName());
            ps.setString(3, note);
            ps.executeUpdate();
        }
    }

    // Одновременные приёмки в одном пункте проверяют свободные места по очереди.
    private void checkCapacity(Connection conn, int pointId) throws SQLException, DataAccessException {
        int capacity;
        String pointSql = "SELECT active, capacity FROM pickup_points WHERE id=? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(pointSql)) {
            ps.setInt(1, pointId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("active")) {
                    throw new DataAccessException("Пункт выдачи закрыт. Выберите другой ПВЗ.");
                }
                capacity = rs.getInt("capacity");
            }
        }
        String countSql = "SELECT COUNT(*) FROM parcels WHERE pickup_point_id=? AND status='READY'";
        try (PreparedStatement ps = conn.prepareStatement(countSql)) {
            ps.setInt(1, pointId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) >= capacity) throw new DataAccessException("В этом ПВЗ нет свободных мест.");
            }
        }
    }

    @Override
    public void deleteById(int id) throws DataAccessException {
        String sql = "DELETE FROM parcels WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось удалить посылку.", e);
        }
    }

    @Override
    public List<ParcelEvent> findEventsByParcelId(int parcelId) throws DataAccessException {
        String sql = "SELECT id, parcel_id, event_status, note, event_time "
                + "FROM parcel_events WHERE parcel_id = ? ORDER BY event_time ASC, id ASC";
        List<ParcelEvent> events = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, parcelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("event_time");
                    LocalDateTime eventTime = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    events.add(new ParcelEvent(
                            rs.getInt("id"),
                            rs.getInt("parcel_id"),
                            rs.getString("event_status"),
                            rs.getString("note"),
                            eventTime
                    ));
                }
            }
            return events;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось загрузить историю посылки.", e);
        }
    }

    private void fillParcelStatement(PreparedStatement ps, Parcel parcel) throws SQLException {
        ps.setString(1, parcel.getTrackingNumber());
        ps.setString(2, parcel.getPickupCode());
        ps.setString(3, parcel.getType().name());
        ps.setString(4, parcel.getDescription());
        ps.setDouble(5, parcel.getWeightKg());
        ps.setDouble(6, parcel.getDeclaredValueKzt());
        ps.setString(7, parcel.getStatus().name());
        ps.setInt(8, parcel.getClientId());
        ps.setInt(9, parcel.getPickupPointId());
        if (parcel.getArrivedAt() != null) {
            ps.setDate(10, Date.valueOf(parcel.getArrivedAt()));
        } else {
            ps.setNull(10, Types.DATE);
        }
        ps.setInt(11, parcel.getStorageDays());
        ps.setDouble(12, parcel.calculateTotalFee());
    }

    private Parcel mapRow(ResultSet rs) throws SQLException {
        ParcelType type = ParcelType.fromDbValue(rs.getString("parcel_type"));
        ParcelStatus status = ParcelStatus.fromDbValue(rs.getString("status"));
        Date arrivedDate = rs.getDate("arrived_at");
        Timestamp createdTs = rs.getTimestamp("created_at");

        return ParcelFactory.create(
                type,
                rs.getInt("id"),
                rs.getString("tracking_number"),
                rs.getString("pickup_code"),
                rs.getString("description"),
                rs.getDouble("weight_kg"),
                rs.getDouble("declared_value_kzt"),
                status,
                rs.getInt("client_id"),
                rs.getInt("pickup_point_id"),
                arrivedDate != null ? arrivedDate.toLocalDate() : null,
                rs.getInt("storage_days"),
                createdTs != null ? createdTs.toLocalDateTime() : LocalDateTime.now()
        );
    }

    private void rollbackQuietly(Connection conn, Exception primary) {
        try {
            conn.rollback();
        } catch (SQLException suppressed) {
            primary.addSuppressed(suppressed);
        }
    }

}

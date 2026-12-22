package kz.pvz.repository.jdbc;

import kz.pvz.config.DatabaseConnection;
import kz.pvz.exception.DataAccessException;
import kz.pvz.model.PickupPoint;
import kz.pvz.repository.PickupPointRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcPickupPointRepository implements PickupPointRepository {
    private final DatabaseConnection db;

    public JdbcPickupPointRepository(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public List<PickupPoint> findAll() throws DataAccessException {
        String sql = "SELECT id, code, name, city, address, phone, capacity, active "
                + "FROM pickup_points ORDER BY city, code";
        List<PickupPoint> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка загрузки списка ПВЗ.", e);
        }
    }

    @Override
    public PickupPoint save(PickupPoint point) throws DataAccessException {
        String sql = "INSERT INTO pickup_points (code, name, city, address, phone, capacity, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, point.getCode());
            ps.setString(2, point.getName());
            ps.setString(3, point.getCity());
            ps.setString(4, point.getAddress());
            ps.setString(5, point.getPhone());
            ps.setInt(6, point.getCapacity());
            ps.setBoolean(7, point.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    point.setId(keys.getInt(1));
                }
            }
            return point;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DataAccessException("ПВЗ с кодом «" + point.getCode() + "» уже существует.", e);
            }
            throw new DataAccessException("Не удалось добавить ПВЗ.", e);
        }
    }

    @Override
    public void update(PickupPoint point) throws DataAccessException {
        String sql = "UPDATE pickup_points SET code = ?, name = ?, city = ?, address = ?, "
                + "phone = ?, capacity = ?, active = ? WHERE id = ? "
                + "AND ? >= (SELECT COUNT(*) FROM parcels WHERE pickup_point_id = ? AND status = 'READY')";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, point.getCode());
            ps.setString(2, point.getName());
            ps.setString(3, point.getCity());
            ps.setString(4, point.getAddress());
            ps.setString(5, point.getPhone());
            ps.setInt(6, point.getCapacity());
            ps.setBoolean(7, point.isActive());
            ps.setInt(8, point.getId());
            ps.setInt(9, point.getCapacity());
            ps.setInt(10, point.getId());
            if (ps.executeUpdate() != 1) {
                throw new DataAccessException("Проверьте вместимость ПВЗ. Она не может быть меньше числа занятых мест.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DataAccessException("ПВЗ с кодом «" + point.getCode() + "» уже существует.", e);
            }
            throw new DataAccessException("Не удалось обновить данные ПВЗ.", e);
        }
    }

    @Override
    public void deleteById(int id) throws DataAccessException {
        String sql = "DELETE FROM pickup_points WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new DataAccessException(
                        "Нельзя удалить ПВЗ: к нему привязаны посылки. Сначала перенесите или удалите их.", e);
            }
            throw new DataAccessException("Не удалось удалить ПВЗ.", e);
        }
    }

    private PickupPoint mapRow(ResultSet rs) throws SQLException {
        return new PickupPoint(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("city"),
                rs.getString("address"),
                rs.getString("phone"),
                rs.getInt("capacity"),
                rs.getBoolean("active")
        );
    }
}

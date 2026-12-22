package kz.pvz.repository.jdbc;

import kz.pvz.config.DatabaseConnection;
import kz.pvz.exception.DataAccessException;
import kz.pvz.model.Client;
import kz.pvz.repository.ClientRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcClientRepository implements ClientRepository {
    private final DatabaseConnection db;

    public JdbcClientRepository(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public List<Client> findAll() throws DataAccessException {
        String sql = "SELECT id, full_name, phone, email, created_at FROM clients ORDER BY full_name";
        List<Client> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка загрузки списка клиентов.", e);
        }
    }

    @Override
    public Client save(Client client) throws DataAccessException {
        String sql = "INSERT INTO clients (full_name, phone, email) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getFullName());
            ps.setString(2, client.getPhone());
            setOptionalString(ps, 3, client.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    client.setId(keys.getInt(1));
                }
            }
            return client;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DataAccessException("Клиент с телефоном «" + client.getPhone() + "» уже существует.", e);
            }
            throw new DataAccessException("Не удалось добавить клиента.", e);
        }
    }

    @Override
    public void update(Client client) throws DataAccessException {
        String sql = "UPDATE clients SET full_name = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getFullName());
            ps.setString(2, client.getPhone());
            setOptionalString(ps, 3, client.getEmail());
            ps.setInt(4, client.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DataAccessException("Клиент с телефоном «" + client.getPhone() + "» уже существует.", e);
            }
            throw new DataAccessException("Не удалось обновить данные клиента.", e);
        }
    }

    @Override
    public void deleteById(int id) throws DataAccessException {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new DataAccessException(
                        "Нельзя удалить клиента: за ним числятся посылки. Сначала удалите их.", e);
            }
            throw new DataAccessException("Не удалось удалить клиента.", e);
        }
    }

    private void setOptionalString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime created = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new Client(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email"),
                created
        );
    }
}

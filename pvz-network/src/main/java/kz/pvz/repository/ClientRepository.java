package kz.pvz.repository;

import kz.pvz.exception.DataAccessException;
import kz.pvz.model.Client;

import java.util.List;

public interface ClientRepository {
    List<Client> findAll() throws DataAccessException;
    Client save(Client client) throws DataAccessException;
    void update(Client client) throws DataAccessException;
    void deleteById(int id) throws DataAccessException;
}

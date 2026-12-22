package kz.pvz.service;

import kz.pvz.exception.DataAccessException;
import kz.pvz.exception.ValidationException;
import kz.pvz.model.Client;
import kz.pvz.repository.ClientRepository;

public class ClientService {
    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public Client create(Client client) throws ValidationException, DataAccessException {
        normalize(client);
        InputValidator.validateClient(client);
        return repository.save(client);
    }

    public void update(Client client) throws ValidationException, DataAccessException {
        normalize(client);
        InputValidator.validateClient(client);
        repository.update(client);
    }

    public void delete(int id) throws DataAccessException {
        repository.deleteById(id);
    }

    private void normalize(Client client) {
        if (client == null) {
            return;
        }
        if (client.getFullName() != null) { client.setFullName(client.getFullName().trim()); }
        if (client.getPhone() != null) { client.setPhone(client.getPhone().trim()); }
        if (client.getEmail() != null) {
            String trimmed = client.getEmail().trim();
            client.setEmail(trimmed.isEmpty() ? null : trimmed);
        }
    }
}

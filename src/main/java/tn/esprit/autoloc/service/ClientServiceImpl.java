package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private static final String ENTITY_NAME = "Client";
    private final IClientRepository clientRepository;

    @Override
    public Client create(Client client) {
        ServiceValidation.requireNullId(client.getIdClient(), ENTITY_NAME);
        validate(client);
        return clientRepository.save(client);
    }

    @Override
    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    @Override
    public Client update(Long id, Client client) {
        validate(client);
        Client existant = findById(id);
        existant.setNom(client.getNom());
        existant.setPrenom(client.getPrenom());
        existant.setEmail(client.getEmail());
        existant.setTelephone(client.getTelephone());
        existant.setNumPermis(client.getNumPermis());
        existant.setDateInscription(client.getDateInscription());
        return clientRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException(ENTITY_NAME, id);
        }
        clientRepository.deleteById(id);
    }

    private void validate(Client client) {
        ServiceValidation.requireNonBlank(client.getNom(), "nom");
        ServiceValidation.requireNonBlank(client.getPrenom(), "prenom");
        ServiceValidation.requireNonBlank(client.getEmail(), "email");
        ServiceValidation.requireNonBlank(client.getNumPermis(), "numPermis");
    }
}

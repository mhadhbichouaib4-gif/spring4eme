package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String ENTITY_NAME = "Vehicule";
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Vehicule create(Vehicule vehicule) {
        ServiceValidation.requireNullId(vehicule.getIdVehicule(), ENTITY_NAME);
        validate(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule findById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        validate(vehicule);
        Vehicule existant = findById(id);
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        existant.setAgence(vehicule.getAgence());
        return vehiculeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException(ENTITY_NAME, id);
        }
        vehiculeRepository.deleteById(id);
    }

    private void validate(Vehicule vehicule) {
        ServiceValidation.requireNonBlank(vehicule.getImmatriculation(), "immatriculation");
        ServiceValidation.requireNonBlank(vehicule.getMarque(), "marque");
        ServiceValidation.requireNonBlank(vehicule.getModele(), "modele");
        ServiceValidation.requireNonNull(vehicule.getCategorie(), "categorie");
        ServiceValidation.requireNonNull(vehicule.getTarifJournalier(), "tarifJournalier");
        ServiceValidation.requireNonNegative(vehicule.getTarifJournalier(), "tarifJournalier");
        ServiceValidation.requireNonNull(vehicule.getStatut(), "statut");
    }
}

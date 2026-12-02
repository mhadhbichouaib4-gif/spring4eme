package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private static final String ENTITY_NAME = "Employe";
    private final IEmployeRepository employeRepository;

    @Override
    public Employe create(Employe employe) {
        ServiceValidation.requireNullId(employe.getIdEmploye(), ENTITY_NAME);
        validate(employe);
        return employeRepository.save(employe);
    }

    @Override
    public Employe findById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Override
    public Employe update(Long id, Employe employe) {
        validate(employe);
        Employe existant = findById(id);
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setRole(employe.getRole());
        existant.setAgence(employe.getAgence());
        return employeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException(ENTITY_NAME, id);
        }
        employeRepository.deleteById(id);
    }

    private void validate(Employe employe) {
        ServiceValidation.requireNonBlank(employe.getNom(), "nom");
        ServiceValidation.requireNonBlank(employe.getPrenom(), "prenom");
        ServiceValidation.requireNonNull(employe.getRole(), "role");
    }
}

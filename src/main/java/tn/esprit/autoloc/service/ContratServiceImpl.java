package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private static final String ENTITY_NAME = "Contrat";
    private final IContratRepository contratRepository;

    @Override
    public Contrat create(Contrat contrat) {
        ServiceValidation.requireNullId(contrat.getIdContrat(), ENTITY_NAME);
        validate(contrat);
        if (contrat.getPaiements() != null) {
            for (Paiement paiement : contrat.getPaiements()) {
                ServiceValidation.requireNonNull(paiement.getMontant(), "paiement.montant");
                ServiceValidation.requireNonNegative(paiement.getMontant(), "paiement.montant");
                ServiceValidation.requireNonNull(paiement.getModePaiement(), "paiement.modePaiement");
                paiement.setContrat(contrat);
            }
        }
        return contratRepository.save(contrat);
    }

    @Override
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat contrat) {
        validate(contrat);
        Contrat existant = findById(id);
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.getValide());
        if (contrat.getReservation() != null) {
            existant.setReservation(contrat.getReservation());
        }
        return contratRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException(ENTITY_NAME, id);
        }
        contratRepository.deleteById(id);
    }

    private void validate(Contrat contrat) {
        ServiceValidation.requireNonNegative(contrat.getMontantTotal(), "montantTotal");
    }
}

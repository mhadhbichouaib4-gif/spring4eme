package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private static final String ENTITY_NAME = "Reservation";
    private final IReservationRepository reservationRepository;

    @Override
    public Reservation create(Reservation reservation) {
        ServiceValidation.requireNullId(reservation.getIdReservation(), ENTITY_NAME);
        validate(reservation);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation update(Long id, Reservation reservation) {
        validate(reservation);
        Reservation existante = findById(id);
        existante.setDateDebut(reservation.getDateDebut());
        existante.setDateFin(reservation.getDateFin());
        existante.setStatut(reservation.getStatut());
        existante.setClient(reservation.getClient());
        existante.setVehicule(reservation.getVehicule());
        return reservationRepository.save(existante);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException(ENTITY_NAME, id);
        }
        reservationRepository.deleteById(id);
    }

    private void validate(Reservation reservation) {
        ServiceValidation.requireNonNull(reservation.getDateDebut(), "dateDebut");
        ServiceValidation.requireNonNull(reservation.getDateFin(), "dateFin");
        ServiceValidation.requireValidDateRange(reservation.getDateDebut(), reservation.getDateFin());
        ServiceValidation.requireNonNull(reservation.getStatut(), "statut");
    }
}

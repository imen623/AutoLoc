package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.ContratRepository;

import java.util.List;

import static tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE;
import static tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE;

@Service
@AllArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository repository;
    private final ContratRepository contratRepository;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return repository.findAll();
    }

    @Override
    public Reservation retrieveReservation(Long id) {
        return repository.findById(id).get();
    }

    @Override
    public Reservation addReservation(Reservation entity) {
        return repository.save(entity);
    }

    @Override
    public void removeReservation(Long id) {
        repository.deleteById(id);
    }

    @Override
    public Reservation modifyReservation(Reservation entity) {
        return repository.save(entity);
    }

    @Override
    @Transactional
    public Reservation ajouterContratReservation(Reservation r) {
        // DONNEES
        Contrat contrat = r.getContrat();
        // Affectation
        assert contrat != null;
        contrat.setReservation(r);
        // save
        contratRepository.save(contrat);
        return repository.save(r);
    }
    //Créer une méthode Scheduler qui s'exécute chaque jour à minuit pour vérifier les réservations
    // expirées et changer automatiquement leur statut de CONFIRMEE à TERMINEE.

    @Transactional
    @Scheduled(cron = "*/5 * * * * *")
    public void updateExpiredReservations() {
        List<Reservation> confirmedReservations =
                repository.findByStatut(StatutReservation.CONFIRMEE);
        System.out.println("Réservations confirmées : " + confirmedReservations.size());
        for (Reservation r : confirmedReservations) {
            if (r.getDateFin().isBefore(java.time.LocalDate.now())) {
                r.setStatut(StatutReservation.TERMINEE);
                repository.save(r);
            }
        }
    }

    //Créer une méthode Scheduler qui s'exécute chaque jour à minuit pour terminer automatiquement
    // les réservations expirées et libérer les véhicules concernés à condition qu'ils ne possèdent
    // aucune autre réservation active.

    @Transactional
    @Scheduled(cron = "*/5 * * * * *")
    @Override
    public void checkAndReleaseVehicles() {
        List<Reservation> Resevationsterminees = repository.findByStatut(StatutReservation.TERMINEE);
        for (Reservation r : Resevationsterminees) {
            Long vehicleId = r.getVehicule().getIdVehicule();
            boolean hasActiveReservations = repository.existsByVehicule_IdVehiculeAndStatut(vehicleId, CONFIRMEE);
            if (!hasActiveReservations) {
                r.getVehicule().setStatut(DISPONIBLE);
                repository.save(r);
                log.info("Véhicule libéré : " + vehicleId);
            }
        }
    }

}

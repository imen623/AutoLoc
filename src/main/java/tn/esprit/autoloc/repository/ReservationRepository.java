package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.util.List;
import tn.esprit.autoloc.domain.StatutReservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    //Créer une méthode Scheduler qui s'exécute chaque jour à minuit pour vérifier les réservations
    // expirées et changer automatiquement leur statut de CONFIRMEE à TERMINEE.

    List<Reservation> findByStatutAndDateFinBefore(String statut, java.time.LocalDate dateFin);
    List<Reservation> findByStatut(StatutReservation statut);
    Reservation findByIdReservation(Long idReservation);

//Créer une méthode Scheduler qui s'exécute chaque jour à minuit pour terminer automatiquement les réservations expirées
  //  et libérer les véhicules concernés à condition qu'ils ne possèdent aucune autre réservation active.

    boolean existsByVehicule_IdVehiculeAndStatut(
            Long idVehicule, StatutReservation statut);}

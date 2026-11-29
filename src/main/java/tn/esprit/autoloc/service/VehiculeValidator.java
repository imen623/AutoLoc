package tn.esprit.autoloc.service;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;

@Component
public class VehiculeValidator {

    public void valider(Vehicule vehicule) {
        if (vehicule == null) {
            throw new IllegalArgumentException("Le vehicule est obligatoire");
        }
        if (vehicule.getTarifJournalier() == null
                || vehicule.getTarifJournalier().signum() <= 0) {
            throw new IllegalArgumentException("Le tarif journalier doit etre strictement positif");
        }
    }
}

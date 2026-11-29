package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.tarification.StrategieTarification;

import java.util.Map;

@Service
public class TarificationService {

    private final Map<String, StrategieTarification> strategies;
    private final VehiculeValidator vehiculeValidator;

    public TarificationService(Map<String, StrategieTarification> strategies,
                              VehiculeValidator vehiculeValidator) {
        this.strategies = Map.copyOf(strategies);
        this.vehiculeValidator = vehiculeValidator;
    }

    public double calculerTarif(Vehicule vehicule, int jours, String typeTarif) {
        vehiculeValidator.valider(vehicule);
        if (jours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être positif");
        }
        if (typeTarif == null || typeTarif.isBlank()) {
            throw new IllegalArgumentException("Le type de tarif est obligatoire");
        }

        StrategieTarification strategie = strategies.get(typeTarif);
        if (strategie == null) {
            throw new IllegalArgumentException("Type de tarif inconnu : " + typeTarif);
        }

        double tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        if (!Double.isFinite(tarifJournalier) || tarifJournalier <= 0) {
            throw new IllegalArgumentException("Le tarif dépasse la précision du calcul");
        }
        double prix = strategie.calculer(tarifJournalier, jours);
        if (!Double.isFinite(prix) || prix <= 0) {
            throw new IllegalArgumentException("Le prix calculé doit être positif et fini");
        }
        return prix;
    }
}

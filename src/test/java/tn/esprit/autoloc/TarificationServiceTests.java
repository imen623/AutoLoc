package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.TarificationService;
import tn.esprit.autoloc.service.VehiculeValidator;
import tn.esprit.autoloc.tarification.StrategieTarification;
import tn.esprit.autoloc.tarification.TarificationEntreprise;
import tn.esprit.autoloc.tarification.TarificationLongueDuree;
import tn.esprit.autoloc.tarification.TarificationStandard;
import tn.esprit.autoloc.tarification.TarificationWeekend;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TarificationServiceTests {

    private final TarificationService service = new TarificationService(Map.of(
            "standard", new TarificationStandard(),
            "weekend", new TarificationWeekend(),
            "longueDuree", new TarificationLongueDuree(),
            "entreprise", new TarificationEntreprise()), new VehiculeValidator());

    @Test
    void appliesEachPolicyToTheSameRental() {
        Vehicule vehicule = vehicule("100.00");

        assertEquals(300.0, service.calculerTarif(vehicule, 3, "standard"), 0.000001);
        assertEquals(270.0, service.calculerTarif(vehicule, 3, "weekend"), 0.000001);
        assertEquals(240.0, service.calculerTarif(vehicule, 3, "longueDuree"), 0.000001);
        assertEquals(255.0, service.calculerTarif(vehicule, 3, "entreprise"), 0.000001);
    }

    @Test
    void acceptsAnotherPolicyWithoutChangingTheService() {
        StrategieTarification promotion = (tarif, jours) -> tarif * jours * 0.50;
        TarificationService extensible = new TarificationService(
                Map.of("promotion", promotion), new VehiculeValidator());

        assertEquals(150.0, extensible.calculerTarif(vehicule("100.00"), 3, "promotion"), 0.000001);
    }

    @Test
    void springInjectsStrategiesByTheirBeanNames() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(TarificationService.class, VehiculeValidator.class,
                    TarificationStandard.class, TarificationWeekend.class,
                    TarificationLongueDuree.class, TarificationEntreprise.class);
            context.refresh();

            TarificationService injected = context.getBean(TarificationService.class);
            assertEquals(255.0, injected.calculerTarif(vehicule("100.00"), 3, "entreprise"), 0.000001);
            assertEquals(240.0, injected.calculerTarif(vehicule("100.00"), 3, "longueDuree"), 0.000001);
        }
    }

    @Test
    void rejectsUnknownOrMissingPolicies() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("100"), 3, "inconnue"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("100"), 3, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("100"), 3, " "));
    }

    @Test
    void rejectsNonPositiveDurations() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("100"), 0, "standard"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("100"), -1, "standard"));
    }

    @Test
    void rejectsMissingOrNonPositiveDailyRates() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(new Vehicule(), 3, "standard"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("0"), 3, "standard"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("-10"), 3, "standard"));
    }

    @Test
    void rejectsMissingVehicles() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(null, 3, "standard"));
    }

    @Test
    void rejectsRatesAndTotalsOutsideTheDoubleRange() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("1E1000"), 3, "standard"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("1E-1000"), 3, "standard"));
        assertThrows(IllegalArgumentException.class,
                () -> service.calculerTarif(vehicule("1E308"), 3, "standard"));
    }

    private Vehicule vehicule(String tarifJournalier) {
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(new BigDecimal(tarifJournalier));
        return vehicule;
    }
}

package tn.esprit.autoloc.control;

import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.TarificationService;
import tn.esprit.autoloc.service.VehiculeService;

@RestController
@AllArgsConstructor
@RequestMapping("/tarification")
public class TarificationRestController {

    private final VehiculeService vehiculeService;
    private final TarificationService tarificationService;

    @Operation(description = "Calculer un tarif : standard, weekend, longueDuree ou entreprise")
    @GetMapping("/vehicule/{idVehicule}")
    public double calculerTarif(@PathVariable("idVehicule") Long idVehicule,
                               @RequestParam("jours") int jours,
                               @RequestParam(value = "typeTarif", defaultValue = "standard") String typeTarif) {
        Vehicule vehicule = vehiculeService.retrieveVehicule(idVehicule);
        return tarificationService.calculerTarif(vehicule, jours, typeTarif);
    }
}

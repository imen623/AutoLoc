package tn.esprit.autoloc;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.control.TarificationRestController;
import tn.esprit.autoloc.control.VehiculeExceptionHandler;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.TarificationService;
import tn.esprit.autoloc.service.VehiculeService;
import tn.esprit.autoloc.service.VehiculeValidator;
import tn.esprit.autoloc.tarification.TarificationEntreprise;
import tn.esprit.autoloc.tarification.TarificationLongueDuree;
import tn.esprit.autoloc.tarification.TarificationStandard;
import tn.esprit.autoloc.tarification.TarificationWeekend;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TarificationEndpointTests {

    private AnnotationConfigApplicationContext contexte;
    private VehiculeService vehiculeService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        contexte = new AnnotationConfigApplicationContext(
                VehiculeValidator.class, TarificationService.class,
                TarificationStandard.class, TarificationWeekend.class,
                TarificationLongueDuree.class, TarificationEntreprise.class);
        vehiculeService = mock(VehiculeService.class);
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        when(vehiculeService.retrieveVehicule(1L)).thenReturn(vehicule);
        TarificationRestController controller = new TarificationRestController(
                vehiculeService, contexte.getBean(TarificationService.class));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new VehiculeExceptionHandler())
                .build();
    }

    @AfterEach
    void fermerContexte() {
        contexte.close();
    }

    @ParameterizedTest
    @CsvSource({"standard,300.0", "weekend,270.0", "longueDuree,240.0", "entreprise,255.0"})
    void calculeAvecLesStrategiesInjecteesParSpring(String politique, double prix) throws Exception {
        mockMvc.perform(get("/tarification/vehicule/1")
                        .param("jours", "3").param("typeTarif", politique))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(prix));
    }

    @Test
    void appliqueStandardQuandLaPolitiqueEstOmise() throws Exception {
        mockMvc.perform(get("/tarification/vehicule/1").param("jours", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(300.0));
    }

    @Test
    void politiqueInconnueRetourneErreur400Explicite() throws Exception {
        mockMvc.perform(get("/tarification/vehicule/1")
                        .param("jours", "3").param("typeTarif", "inconnu"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(containsString("inconnu")));
    }

    @Test
    void dureeNulleRetourneErreur400() throws Exception {
        mockMvc.perform(get("/tarification/vehicule/1").param("jours", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void vehiculeIntrouvableRetourneErreur404() throws Exception {
        when(vehiculeService.retrieveVehicule(99L)).thenThrow(new NoSuchElementException());

        mockMvc.perform(get("/tarification/vehicule/99").param("jours", "3"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}

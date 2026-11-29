package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.control.VehiculeExceptionHandler;
import tn.esprit.autoloc.control.VehiculeRestController;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.JournalisationService;
import tn.esprit.autoloc.service.VehiculeServiceImpl;
import tn.esprit.autoloc.service.VehiculeValidator;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VehiculeEndpointWorkshopTests {

    private VehiculeRepository repository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        repository = mock(VehiculeRepository.class);
        VehiculeServiceImpl service = new VehiculeServiceImpl(mock(EquipementRepository.class),
                repository, new VehiculeValidator(), mock(JournalisationService.class));
        mockMvc = MockMvcBuilders.standaloneSetup(new VehiculeRestController(service))
                .setControllerAdvice(new VehiculeExceptionHandler()).build();
    }

    @Test
    void routeAjoutExistanteConserveLeVehiculeSauvegardeDansLaReponse() throws Exception {
        when(repository.save(any(Vehicule.class))).thenAnswer(invocation -> {
            Vehicule vehicule = invocation.getArgument(0);
            vehicule.setIdVehicule(42L);
            return vehicule;
        });

        mockMvc.perform(post("/vehicule/add-vehicule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"immatriculation":"123-TN-456","marque":"Toyota",
                                 "modele":"Yaris","categorie":"CITADINE",
                                 "statut":"DISPONIBLE","tarifJournalier":100.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idVehicule").value(42))
                .andExpect(jsonPath("$.immatriculation").value("123-TN-456"))
                .andExpect(jsonPath("$.tarifJournalier").value(100.0));
    }

    @Test
    void tarifNonPositifRetourne400SansSauvegarde() throws Exception {
        mockMvc.perform(post("/vehicule/add-vehicule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tarifJournalier\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(repository);
    }
}

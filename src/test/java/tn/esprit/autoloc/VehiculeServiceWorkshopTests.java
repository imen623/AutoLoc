package tn.esprit.autoloc;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.JournalisationService;
import tn.esprit.autoloc.service.VehiculeServiceImpl;
import tn.esprit.autoloc.service.VehiculeValidator;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class VehiculeServiceWorkshopTests {

    private VehiculeRepository repository;
    private VehiculeValidator validator;
    private JournalisationService journalisation;
    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(VehiculeRepository.class);
        validator = spy(new VehiculeValidator());
        journalisation = mock(JournalisationService.class);
        service = new VehiculeServiceImpl(mock(EquipementRepository.class), repository,
                validator, journalisation);
    }

    @Test
    void validePuisJournaliseLaDemandeAvantSauvegarde() {
        Vehicule demande = new Vehicule();
        demande.setTarifJournalier(new BigDecimal("100.00"));
        Vehicule sauvegarde = new Vehicule();
        sauvegarde.setIdVehicule(42L);
        when(repository.save(demande)).thenReturn(sauvegarde);

        assertSame(sauvegarde, service.addVehicule(demande));

        InOrder ordre = inOrder(validator, repository, journalisation);
        ordre.verify(validator).valider(demande);
        ordre.verify(journalisation).journaliser("Demande d'ajout du vehicule");
        ordre.verify(repository).save(demande);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0.00", "-10.00"})
    void refuseTarifInvalideSansSauvegarderNiJournaliser(String montant) {
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(montant == null ? null : new BigDecimal(montant));

        assertThrows(IllegalArgumentException.class, () -> service.addVehicule(vehicule));

        verifyNoInteractions(repository, journalisation);
    }

    @Test
    void refuseVehiculeAbsentSansSauvegarderNiJournaliser() {
        assertThrows(IllegalArgumentException.class, () -> service.addVehicule(null));

        verifyNoInteractions(repository, journalisation);
    }

    @Test
    void echecSauvegardeJournaliseUniquementLaDemande() {
        Vehicule vehicule = new Vehicule();
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        when(repository.save(vehicule)).thenThrow(new IllegalStateException("Persistance indisponible"));

        assertThrows(IllegalStateException.class, () -> service.addVehicule(vehicule));

        verify(journalisation).journaliser("Demande d'ajout du vehicule");
        verifyNoMoreInteractions(journalisation);
    }
}

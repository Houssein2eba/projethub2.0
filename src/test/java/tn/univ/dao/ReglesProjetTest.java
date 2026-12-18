package tn.univ.dao;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import tn.univ.model.Role;
import tn.univ.model.StatutSujet;
import tn.univ.util.ReglesProjet;

class ReglesProjetTest {
  @Test
  void progressionEstNulleSansFonctionnalite() {
    assertEquals(0.0, FonctionnaliteDAO.calculerProgression(0, 0));
  }

  @Test
  void progressionEstCalculeeSelonLesFonctionnalitesTerminees() {
    assertEquals(60.0, FonctionnaliteDAO.calculerProgression(5, 3));
  }

  @Test
  void noteDoitResterEntreZeroEtVingt() {
    assertDoesNotThrow(() -> GroupeDAO.validerNote(new BigDecimal("0")));
    assertDoesNotThrow(() -> GroupeDAO.validerNote(new BigDecimal("20")));
    assertThrows(IllegalArgumentException.class,
        () -> GroupeDAO.validerNote(new BigDecimal("-0.01")));
    assertThrows(IllegalArgumentException.class,
        () -> GroupeDAO.validerNote(new BigDecimal("20.01")));
  }

  @Test
  void groupeNePeutPasEtreCreeApresLeDelai() {
    assertThrows(IllegalStateException.class, () -> ReglesProjet.verifierCreationGroupe(true));
    assertDoesNotThrow(() -> ReglesProjet.verifierCreationGroupe(false));
  }

  @Test
  void compositionValideeEstVerrouillee() {
    assertThrows(IllegalStateException.class,
        () -> ReglesProjet.verifierCompositionGroupe(StatutSujet.VALIDE));
    assertDoesNotThrow(() -> ReglesProjet.verifierCompositionGroupe(StatutSujet.REFUSE));
  }

  @Test
  void unGroupeRefusePeutReproposerApresLeDelai() {
    assertDoesNotThrow(
        () -> ReglesProjet.verifierDepotSujet(true, StatutSujet.REFUSE));
    assertThrows(IllegalStateException.class,
        () -> ReglesProjet.verifierDepotSujet(true, null));
  }

  @Test
  void seulUnEnseignantPeutNoter() {
    assertDoesNotThrow(() -> ReglesProjet.verifierEnseignant(Role.ENSEIGNANT));
    assertThrows(SecurityException.class,
        () -> ReglesProjet.verifierEnseignant(Role.ETUDIANT));
  }
}

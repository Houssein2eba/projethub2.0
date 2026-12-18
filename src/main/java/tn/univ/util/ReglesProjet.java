package tn.univ.util;

import tn.univ.model.Role;
import tn.univ.model.StatutSujet;
import java.math.BigDecimal;

/** Central business rules shared by project persistence and HTTP actions. */
public final class ReglesProjet {
  private ReglesProjet() {}

  public static void verifierCreationGroupe(boolean delaiDepasse) {
    if (delaiDepasse)
      throw new IllegalStateException("La periode de depot des sujets est terminee.");
  }

  public static void verifierCompositionGroupe(StatutSujet statut) {
    if (statut == StatutSujet.VALIDE)
      throw new IllegalStateException(
          "Le sujet a ete valide : la composition du groupe est definitive, vous ne pouvez plus le quitter ni le rejoindre.");
  }

  public static void verifierDepotSujet(boolean delaiDepasse, StatutSujet statutCourant) {
    if (statutCourant == StatutSujet.VALIDE)
      throw new IllegalStateException("Le sujet de ce groupe est deja valide.");
    if (delaiDepasse && statutCourant != StatutSujet.REFUSE)
      throw new IllegalStateException(
          "La periode de depot des sujets est terminee. Seuls les groupes dont le sujet a ete refuse peuvent en proposer un nouveau.");
  }

  public static void verifierNote(BigDecimal note) {
    if (note == null || note.compareTo(BigDecimal.ZERO) < 0
        || note.compareTo(BigDecimal.valueOf(20)) > 0)
      throw new IllegalArgumentException("La note doit etre comprise entre 0 et 20.");
  }

  public static void verifierEnseignant(Role role) {
    if (role != Role.ENSEIGNANT)
      throw new SecurityException("Seul un enseignant peut attribuer une note.");
  }
}

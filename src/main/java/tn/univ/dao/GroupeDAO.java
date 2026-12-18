package tn.univ.dao;

import tn.univ.model.*;
import tn.univ.util.*;
import java.sql.*;
import java.util.*;

/** Handles groups, memberships and the maximum group size. */
public class GroupeDAO {
  /** Finds the group of a student, if it exists. */
  public Optional<Long> groupeIdEtudiant(long eid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("SELECT groupe_id FROM membre_groupe WHERE etudiant_id=?")) {
      p.setLong(1, eid);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? Optional.of(r.getLong(1)) : Optional.empty();
      }
    }
  }

  /** Atomically creates a group and makes the student its first member. */
  public long creer(long eid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        verifierDelaiOuvert(c);
        if (existeMembre(c, eid))
          throw new SQLException("Etudiant deja membre.");
        int numero;
        try (PreparedStatement p =
                 c.prepareStatement("SELECT COALESCE(MAX(numero),0)+1 FROM groupe FOR UPDATE");
            ResultSet r = p.executeQuery()) {
          r.next();
          numero = r.getInt(1);
        }
        long gid;
        try (PreparedStatement p = c.prepareStatement(
                 "INSERT INTO groupe(numero) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
          p.setInt(1, numero);
          p.executeUpdate();
          try (ResultSet r = p.getGeneratedKeys()) {
            r.next();
            gid = r.getLong(1);
          }
        }
        try (PreparedStatement p = c.prepareStatement(
                 "INSERT INTO membre_groupe(groupe_id,etudiant_id) VALUES(?,?)")) {
          p.setLong(1, gid);
          p.setLong(2, eid);
          p.executeUpdate();
        }
        c.commit();
        return gid;
      } catch (Exception e) {
        c.rollback();
        throw e;
      }
    }
  }

  /** Atomically joins a student to a group after capacity and approval checks. */
  public void rejoindre(long eid, long gid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        if (existeMembre(c, eid))
          throw new SQLException("Vous appartenez deja a un groupe.");
        verrouillerGroupe(c, gid);
        verifierGroupeNonValide(c, gid);
        int max;
        try (PreparedStatement p = c.prepareStatement(
                 "SELECT nombre_max_membres FROM parametre WHERE id=1 FOR UPDATE");
            ResultSet r = p.executeQuery()) {
          if (!r.next())
            throw new SQLException("Parametres de l'application introuvables.");
          max = r.getInt(1);
        }
        int count;
        try (PreparedStatement p = c.prepareStatement(
                 "SELECT COUNT(*) FROM membre_groupe WHERE groupe_id=?")) {
          p.setLong(1, gid);
          try (ResultSet r = p.executeQuery()) {
            r.next();
            count = r.getInt(1);
          }
        }
        if (count >= max)
          throw new SQLException("Groupe complet.");
        try (PreparedStatement p = c.prepareStatement(
                 "INSERT INTO membre_groupe(groupe_id,etudiant_id) VALUES(?,?)")) {
          p.setLong(1, gid);
          p.setLong(2, eid);
          p.executeUpdate();
        }
        c.commit();
      } catch (Exception e) {
        c.rollback();
        throw e;
      }
    }
  }

  /** Removes a student and deletes an empty group, unless its subject is approved. */
  public void quitter(long eid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        Long gid = null;
        try (PreparedStatement p = c.prepareStatement(
                 "SELECT groupe_id FROM membre_groupe WHERE etudiant_id=? FOR UPDATE")) {
          p.setLong(1, eid);
          try (ResultSet r = p.executeQuery()) {
            if (r.next())
              gid = r.getLong(1);
          }
        }
        if (gid != null) {
          verrouillerGroupe(c, gid);
          verifierGroupeNonValide(c, gid);
          try (PreparedStatement p =
                   c.prepareStatement("DELETE FROM membre_groupe WHERE etudiant_id=?")) {
            p.setLong(1, eid);
            p.executeUpdate();
          }
          try (PreparedStatement p = c.prepareStatement(
                   "DELETE FROM groupe WHERE id=? AND NOT EXISTS"
                       + "(SELECT 1 FROM membre_groupe WHERE groupe_id=?)")) {
            p.setLong(1, gid);
            p.setLong(2, gid);
            p.executeUpdate();
          }
        }
        c.commit();
      } catch (Exception e) {
        c.rollback();
        throw e;
      }
    }
  }

  private void verifierDelaiOuvert(Connection c) throws SQLException {
    try (PreparedStatement p = c.prepareStatement(
             "SELECT date_limite_sujets, NOW() AS maintenant FROM parametre WHERE id=1 FOR UPDATE");
        ResultSet r = p.executeQuery()) {
      if (!r.next())
        throw new SQLException("Parametres de l'application introuvables.");
      Timestamp limite = r.getTimestamp("date_limite_sujets");
      ReglesProjet.verifierCreationGroupe(
          limite != null && r.getTimestamp("maintenant").after(limite));
    }
  }

  private void verrouillerGroupe(Connection c, long gid) throws SQLException {
    try (PreparedStatement p = c.prepareStatement("SELECT id FROM groupe WHERE id=? FOR UPDATE")) {
      p.setLong(1, gid);
      try (ResultSet r = p.executeQuery()) {
        if (!r.next())
          throw new SQLException("Groupe introuvable.");
      }
    }
  }

  private void verifierGroupeNonValide(Connection c, long gid) throws SQLException {
    try (PreparedStatement p = c.prepareStatement(
             "SELECT statut FROM sujet WHERE groupe_id=? ORDER BY id DESC LIMIT 1 FOR UPDATE")) {
      p.setLong(1, gid);
      try (ResultSet r = p.executeQuery()) {
        if (r.next())
          ReglesProjet.verifierCompositionGroupe(StatutSujet.valueOf(r.getString(1)));
      }
    }
  }

  private boolean existeMembre(Connection c, long eid) throws SQLException {
    try (PreparedStatement p =
             c.prepareStatement("SELECT 1 FROM membre_groupe WHERE etudiant_id=?")) {
      p.setLong(1, eid);
      try (ResultSet r = p.executeQuery()) {
        return r.next();
      }
    }
  }

  /** Lists groups with their members in a single query. */
  public List<Groupe> lister() throws SQLException {
    List<Groupe> groupes = new ArrayList<>();
    String q = "SELECT g.id,g.numero,g.date_creation,g.note,u.id uid,u.nom,u.prenom FROM groupe g LEFT "
               + "JOIN membre_groupe m ON m.groupe_id=g.id LEFT JOIN utilisateur u ON "
               + "u.id=m.etudiant_id ORDER BY g.numero,u.nom";
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(q);
        ResultSet r = p.executeQuery()) {
      Map<Long, Groupe> parId = new LinkedHashMap<>();
      while (r.next()) {
        Groupe groupe = parId.computeIfAbsent(r.getLong("id"), id -> {
          Groupe value = new Groupe();
          try {
            value.setId(id);
            value.setNumero(r.getInt("numero"));
            value.setDateCreation(r.getTimestamp("date_creation").toLocalDateTime());
            value.setNote(r.getBigDecimal("note"));
          } catch (SQLException e) {
            throw new RuntimeException(e);
          }
          return value;
        });
        if (r.getObject("uid") != null) {
          Utilisateur membre = new Utilisateur();
          membre.setId(r.getLong("uid"));
          membre.setNom(r.getString("nom"));
          membre.setPrenom(r.getString("prenom"));
          groupe.getMembres().add(membre);
        }
      }
      groupes.addAll(parId.values());
    }
    return groupes;
  }

  /** Finds one group by its database identifier. */
  public Optional<Groupe> parId(long id) throws SQLException {
    return lister().stream().filter(g -> g.getId() == id).findFirst();
  }

  /** Reads the configured maximum number of members. */
  public int maxMembres() throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("SELECT nombre_max_membres FROM parametre WHERE id=1");
        ResultSet r = p.executeQuery()) {
      if (!r.next())
        throw new SQLException("Parametres de l'application introuvables.");
      return r.getInt(1);
    }
  }

  /** Changes the configured maximum after validating its range. */
  public void changerMax(int max) throws SQLException {
    if (max < 2 || max > 10)
      throw new IllegalArgumentException("Valeur entre 2 et 10.");
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("UPDATE parametre SET nombre_max_membres=? WHERE id=1")) {
      p.setInt(1, max);
      if (p.executeUpdate() != 1)
        throw new SQLException("Parametres de l'application introuvables.");
    }
  }

  /** Stores a teacher-assigned grade and its author. */
  public void noter(long groupeId, java.math.BigDecimal note, long enseignantId) throws SQLException {
    validerNote(note);
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "UPDATE groupe SET note=?,note_enseignant_id=? WHERE id=?")) {
      p.setBigDecimal(1, note);
      p.setLong(2, enseignantId);
      p.setLong(3, groupeId);
      if (p.executeUpdate() != 1)
        throw new SQLException("Groupe introuvable.");
    }
  }

  public static void validerNote(java.math.BigDecimal note) {
    ReglesProjet.verifierNote(note);
  }
}

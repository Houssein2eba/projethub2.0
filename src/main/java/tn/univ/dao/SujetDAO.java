package tn.univ.dao;
import tn.univ.model.*;
import tn.univ.util.*;
import java.sql.*;
import java.util.*;

/** Handles project-subject creation, approval and rejection. */
public class SujetDAO {
  // Converts one subject database row into a Java object.
  private Sujet map(ResultSet r) throws SQLException {
    Sujet s = new Sujet();
    s.setId(r.getLong("id"));
    s.setGroupeId(r.getLong("groupe_id"));
    s.setTitre(r.getString("titre"));
    s.setDescription(r.getString("description"));
    s.setStatut(StatutSujet.valueOf(r.getString("statut")));
    return s;
  }
  /** Finds the most recently submitted subject for a group. */
  public Optional<Sujet> parGroupe(long gid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT * FROM sujet WHERE groupe_id=? ORDER BY id DESC LIMIT 1")) {
      p.setLong(1, gid);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? Optional.of(map(r)) : Optional.empty();
      }
    }
  }
  /** Submits a new subject, preserving rejected proposals as history. */
  public void enregistrer(long gid, String titre, String desc) throws SQLException {
    if (titre == null || titre.isBlank() || desc == null || desc.isBlank())
      throw new IllegalArgumentException("Le titre et la description sont obligatoires.");
    try (Connection c = DatabaseConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM groupe WHERE id=? FOR UPDATE")) {
          p.setLong(1, gid);
          try (ResultSet r = p.executeQuery()) {
            if (!r.next())
              throw new SQLException("Groupe introuvable.");
          }
        }
        Sujet precedent = null;
        try (PreparedStatement p = c.prepareStatement(
                 "SELECT * FROM sujet WHERE groupe_id=? ORDER BY id DESC LIMIT 1 FOR UPDATE")) {
          p.setLong(1, gid);
          try (ResultSet r = p.executeQuery()) {
            if (r.next())
              precedent = map(r);
          }
        }
        boolean delaiDepasse;
        try (PreparedStatement p = c.prepareStatement(
                 "SELECT date_limite_sujets IS NOT NULL AND NOW()>date_limite_sujets "
                     + "FROM parametre WHERE id=1 FOR UPDATE");
            ResultSet r = p.executeQuery()) {
          if (!r.next())
            throw new SQLException("Parametres de l'application introuvables.");
          delaiDepasse = r.getBoolean(1);
        }
        ReglesProjet.verifierDepotSujet(delaiDepasse,
            precedent == null ? null : precedent.getStatut());

        if (precedent != null && precedent.getStatut() == StatutSujet.REFUSE) {
          try (PreparedStatement p = c.prepareStatement(
                   "INSERT INTO sujet(groupe_id,titre,description,statut) VALUES(?,?,?,'EN_ATTENTE')")) {
            p.setLong(1, gid);
            p.setString(2, titre);
            p.setString(3, desc);
            p.executeUpdate();
          }
        } else if (precedent != null) {
          try (PreparedStatement p = c.prepareStatement(
                   "UPDATE sujet SET titre=?,description=?,statut='EN_ATTENTE' WHERE id=?")) {
            p.setString(1, titre);
            p.setString(2, desc);
            p.setLong(3, precedent.getId());
            p.executeUpdate();
          }
        } else {
          try (PreparedStatement p = c.prepareStatement(
                   "INSERT INTO sujet(groupe_id,titre,description,statut) VALUES(?,?,?,'EN_ATTENTE')")) {
            p.setLong(1, gid);
            p.setString(2, titre);
            p.setString(3, desc);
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
  /** Applies an approval or rejection decision made by the teacher. */
  public void decision(long sid, StatutSujet statut) throws SQLException {
    if (statut == StatutSujet.EN_ATTENTE)
      throw new IllegalArgumentException();
    try (Connection c = DatabaseConnection.getConnection()) {
      c.setAutoCommit(false);
      try {
        long gid;
        try (PreparedStatement p = c.prepareStatement("SELECT groupe_id FROM sujet WHERE id=?")) {
          p.setLong(1, sid);
          try (ResultSet r = p.executeQuery()) {
            if (!r.next())
              throw new SQLException("Sujet introuvable.");
            gid = r.getLong(1);
          }
        }
        try (PreparedStatement p = c.prepareStatement("SELECT id FROM groupe WHERE id=? FOR UPDATE")) {
          p.setLong(1, gid);
          try (ResultSet r = p.executeQuery()) {
            if (!r.next())
              throw new SQLException("Groupe introuvable.");
          }
        }
        try (PreparedStatement p = c.prepareStatement(
                 "UPDATE sujet SET statut=? WHERE id=? AND statut='EN_ATTENTE'")) {
          p.setString(1, statut.name());
          p.setLong(2, sid);
          if (p.executeUpdate() != 1)
            throw new SQLException("Seul un sujet en attente peut recevoir une decision.");
        }
        c.commit();
      } catch (Exception e) {
        c.rollback();
        throw e;
      }
    }
  }
  /** Lists the latest proposal for each group, newest first. */
  public List<Sujet> lister() throws SQLException {
    List<Sujet> x = new ArrayList<>();
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT s.* FROM sujet s JOIN (SELECT groupe_id,MAX(id) id FROM sujet "
                + "GROUP BY groupe_id) courant ON courant.id=s.id ORDER BY s.id DESC");
        ResultSet r = p.executeQuery()) {
      while (r.next()) x.add(map(r));
    }
    return x;
  }
}

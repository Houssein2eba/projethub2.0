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
  /** Finds the subject submitted by a group. */
  public Optional<Sujet> parGroupe(long gid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement("SELECT * FROM sujet WHERE groupe_id=?")) {
      p.setLong(1, gid);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? Optional.of(map(r)) : Optional.empty();
      }
    }
  }
  /** Adds or resets a subject for a group that is not already approved. */
  public void enregistrer(long gid, String titre, String desc) throws SQLException {
    Optional<Sujet> old = parGroupe(gid);
    if (old.isPresent() && old.get().getStatut() == StatutSujet.VALIDE)
      throw new SQLException("Sujet deja valide.");
    String q = "INSERT INTO sujet(groupe_id,titre,description,statut) VALUES(?,?,?,'EN_ATTENTE') "
               + "ON DUPLICATE KEY UPDATE "
               + "titre=VALUES(titre),description=VALUES(description),statut='EN_ATTENTE'";
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(q)) {
      p.setLong(1, gid);
      p.setString(2, titre);
      p.setString(3, desc);
      p.executeUpdate();
    }
  }
  /** Applies an approval or rejection decision made by the teacher. */
  public void decision(long sid, StatutSujet statut) throws SQLException {
    if (statut == StatutSujet.EN_ATTENTE)
      throw new IllegalArgumentException();
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement("UPDATE sujet SET statut=? WHERE id=?")) {
      p.setString(1, statut.name());
      p.setLong(2, sid);
      p.executeUpdate();
    }
  }
  /** Lists all subjects, newest first. */
  public List<Sujet> lister() throws SQLException {
    List<Sujet> x = new ArrayList<>();
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement("SELECT * FROM sujet ORDER BY id DESC");
        ResultSet r = p.executeQuery()) {
      while (r.next()) x.add(map(r));
    }
    return x;
  }
}

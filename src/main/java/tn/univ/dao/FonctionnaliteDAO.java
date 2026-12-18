package tn.univ.dao;

import tn.univ.model.Fonctionnalite;
import tn.univ.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

/** Persists group project features and computes their progress. */
public class FonctionnaliteDAO {
  private Fonctionnalite map(ResultSet r) throws SQLException {
    Fonctionnalite f = new Fonctionnalite();
    f.setId(r.getLong("id"));
    f.setGroupeId(r.getLong("groupe_id"));
    f.setNom(r.getString("nom"));
    f.setTerminee(r.getBoolean("terminee"));
    return f;
  }

  public List<Fonctionnalite> parGroupe(long groupeId) throws SQLException {
    List<Fonctionnalite> result = new ArrayList<>();
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT * FROM fonctionnalite WHERE groupe_id=? ORDER BY id")) {
      p.setLong(1, groupeId);
      try (ResultSet r = p.executeQuery()) {
        while (r.next())
          result.add(map(r));
      }
    }
    return result;
  }

  public double progression(long groupeId) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT COUNT(*) total, COALESCE(SUM(terminee),0) terminees "
                + "FROM fonctionnalite WHERE groupe_id=?")) {
      p.setLong(1, groupeId);
      try (ResultSet r = p.executeQuery()) {
        r.next();
        return calculerProgression(r.getInt("total"), r.getInt("terminees"));
      }
    }
  }

  public static double calculerProgression(int total, int terminees) {
    if (total < 0 || terminees < 0 || terminees > total)
      throw new IllegalArgumentException("Nombre de fonctionnalites incoherent.");
    return total == 0 ? 0 : terminees * 100.0 / total;
  }

  public void ajouter(long groupeId, String nom) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "INSERT INTO fonctionnalite(groupe_id,nom) VALUES(?,?)")) {
      p.setLong(1, groupeId);
      p.setString(2, nom);
      p.executeUpdate();
    }
  }

  public void modifier(long id, long groupeId, String nom, Boolean terminee) throws SQLException {
    String sql = terminee == null
        ? "UPDATE fonctionnalite SET nom=? WHERE id=? AND groupe_id=?"
        : "UPDATE fonctionnalite SET nom=?,terminee=? WHERE id=? AND groupe_id=?";
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(sql)) {
      p.setString(1, nom);
      if (terminee == null) {
        p.setLong(2, id);
        p.setLong(3, groupeId);
      } else {
        p.setBoolean(2, terminee);
        p.setLong(3, id);
        p.setLong(4, groupeId);
      }
      if (p.executeUpdate() != 1)
        throw new SQLException("Fonctionnalite introuvable pour ce groupe.");
    }
  }

  public void supprimer(long id, long groupeId) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "DELETE FROM fonctionnalite WHERE id=? AND groupe_id=?")) {
      p.setLong(1, id);
      p.setLong(2, groupeId);
      if (p.executeUpdate() != 1)
        throw new SQLException("Fonctionnalite introuvable pour ce groupe.");
    }
  }

  public void setTerminee(long id, long groupeId, boolean terminee) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "UPDATE fonctionnalite SET terminee=? WHERE id=? AND groupe_id=?")) {
      p.setBoolean(1, terminee);
      p.setLong(2, id);
      p.setLong(3, groupeId);
      if (p.executeUpdate() != 1)
        throw new SQLException("Fonctionnalite introuvable pour ce groupe.");
    }
  }
}

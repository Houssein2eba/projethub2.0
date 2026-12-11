package tn.univ.dao;
import tn.univ.model.*;
import tn.univ.util.*;
import java.sql.*;
import java.util.*;

/** Stores and reads a group's PDF and GitHub deliverables. */
public class LivrableDAO {
  // Converts one deliverable database row into a Java object.
  private Livrable map(ResultSet r) throws SQLException {
    Livrable l = new Livrable();
    l.setId(r.getLong("id"));
    l.setGroupeId(r.getLong("groupe_id"));
    l.setCheminRapport(r.getString("chemin_rapport"));
    l.setLienGithub(r.getString("lien_github"));
    Timestamp t = r.getTimestamp("date_depot");
    if (t != null)
      l.setDateDepot(t.toLocalDateTime());
    return l;
  }
  /** Finds deliverables for a group. */
  public Optional<Livrable> parGroupe(long gid) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement("SELECT * FROM livrable WHERE groupe_id=?")) {
      p.setLong(1, gid);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? Optional.of(map(r)) : Optional.empty();
      }
    }
  }
  /** Inserts or updates the single deliverable record for a group. */
  public void enregistrer(long gid, String path, String github) throws SQLException {
    String q = "INSERT INTO livrable(groupe_id,chemin_rapport,lien_github) VALUES(?,?,?) ON "
               + "DUPLICATE KEY UPDATE "
               + "chemin_rapport=COALESCE(VALUES(chemin_rapport),chemin_rapport),lien_github="
               + "VALUES(lien_github)";
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(q)) {
      p.setLong(1, gid);
      p.setString(2, path);
      p.setString(3, github);
      p.executeUpdate();
    }
  }
}

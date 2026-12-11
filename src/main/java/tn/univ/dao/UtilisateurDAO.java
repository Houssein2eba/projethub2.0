package tn.univ.dao;
import tn.univ.model.*;
import tn.univ.util.*;
import java.sql.*;
import java.util.*;

/** Reads and changes users in the MySQL database. */
public class UtilisateurDAO {
  // Converts one database row into a Java object.
  private Utilisateur map(ResultSet r) throws SQLException {
    return new Utilisateur(r.getLong("id"), r.getString("identifiant_etudiant"), r.getString("nom"),
        r.getString("prenom"), r.getString("email"), r.getString("mot_de_passe_hash"),
        Role.valueOf(r.getString("role")));
  }
  /** Finds a user by email, or returns an empty result. */
  public Optional<Utilisateur> parEmail(String email) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement("SELECT * FROM utilisateur WHERE email=?")) {
      p.setString(1, email);
      try (ResultSet r = p.executeQuery()) {
        return r.next() ? Optional.of(map(r)) : Optional.empty();
      }
    }
  }
  /** Lists only users with the ETUDIANT role. */
  public List<Utilisateur> listerEtudiants() throws SQLException {
    List<Utilisateur> x = new ArrayList<>();
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT * FROM utilisateur WHERE role='ETUDIANT' ORDER BY nom,prenom");
        ResultSet r = p.executeQuery()) {
      while (r.next()) x.add(map(r));
    }
    return x;
  }
  /** Creates a student account with a BCrypt password. */
  public void ajouterEtudiant(Utilisateur u, String motDePasse) throws SQLException {
    String q =
        "INSERT INTO utilisateur(identifiant_etudiant,nom,prenom,email,mot_de_passe_hash,role) "
        + "VALUES(?,?,?,?,?,'ETUDIANT')";
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(q)) {
      p.setString(1, u.getIdentifiantEtudiant());
      p.setString(2, u.getNom());
      p.setString(3, u.getPrenom());
      p.setString(4, u.getEmail());
      p.setString(5, PasswordUtil.hash(motDePasse));
      p.executeUpdate();
    }
  }
  /** Deletes a student only if the selected account has that role. */
  public void supprimerEtudiant(long id) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("DELETE FROM utilisateur WHERE id=? AND role='ETUDIANT'")) {
      p.setLong(1, id);
      p.executeUpdate();
    }
  }
}

package tn.univ.dao;

import tn.univ.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/** Reads and updates the application-wide submission deadline. */
public class ParametreDAO {
  public Optional<LocalDateTime> dateLimiteSujets() throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT date_limite_sujets FROM parametre WHERE id=1");
        ResultSet r = p.executeQuery()) {
      if (!r.next())
        throw new SQLException("Parametres de l'application introuvables.");
      Timestamp date = r.getTimestamp(1);
      return date == null ? Optional.empty() : Optional.of(date.toLocalDateTime());
    }
  }

  public boolean delaiSujetsDepasse() throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p = c.prepareStatement(
            "SELECT date_limite_sujets IS NOT NULL AND NOW()>date_limite_sujets "
                + "FROM parametre WHERE id=1");
        ResultSet r = p.executeQuery()) {
      if (!r.next())
        throw new SQLException("Parametres de l'application introuvables.");
      return r.getBoolean(1);
    }
  }

  public void changerDateLimite(LocalDateTime date) throws SQLException {
    try (Connection c = DatabaseConnection.getConnection();
        PreparedStatement p =
            c.prepareStatement("UPDATE parametre SET date_limite_sujets=? WHERE id=1")) {
      if (date == null)
        p.setNull(1, Types.TIMESTAMP);
      else
        p.setTimestamp(1, Timestamp.valueOf(date));
      if (p.executeUpdate() != 1)
        throw new SQLException("Parametres de l'application introuvables.");
    }
  }
}

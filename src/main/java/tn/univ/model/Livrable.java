package tn.univ.model;

/** Represents the PDF and GitHub deliverables of a group. */
import java.time.LocalDateTime;
public class Livrable {
  private long id, groupeId;
  private String cheminRapport, lienGithub;
  private LocalDateTime dateDepot;
  public long getId() {
    return id;
  }
  public void setId(long v) {
    id = v;
  }
  public long getGroupeId() {
    return groupeId;
  }
  public void setGroupeId(long v) {
    groupeId = v;
  }
  public String getCheminRapport() {
    return cheminRapport;
  }
  public void setCheminRapport(String v) {
    cheminRapport = v;
  }
  public String getLienGithub() {
    return lienGithub;
  }
  public void setLienGithub(String v) {
    lienGithub = v;
  }
  public LocalDateTime getDateDepot() {
    return dateDepot;
  }
  public void setDateDepot(LocalDateTime v) {
    dateDepot = v;
  }
}

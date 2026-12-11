package tn.univ.model;

/** Represents the project subject submitted by a group. */
public class Sujet {
  private long id, groupeId;
  private String titre, description;
  private StatutSujet statut;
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
  public String getTitre() {
    return titre;
  }
  public void setTitre(String v) {
    titre = v;
  }
  public String getDescription() {
    return description;
  }
  public void setDescription(String v) {
    description = v;
  }
  public StatutSujet getStatut() {
    return statut;
  }
  public void setStatut(StatutSujet v) {
    statut = v;
  }
}

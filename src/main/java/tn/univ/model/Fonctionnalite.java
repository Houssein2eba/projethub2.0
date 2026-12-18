package tn.univ.model;

/** One planned project feature owned by a group. */
public class Fonctionnalite {
  private long id;
  private long groupeId;
  private String nom;
  private boolean terminee;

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
  public String getNom() {
    return nom;
  }
  public void setNom(String v) {
    nom = v;
  }
  public boolean isTerminee() {
    return terminee;
  }
  public void setTerminee(boolean v) {
    terminee = v;
  }
}

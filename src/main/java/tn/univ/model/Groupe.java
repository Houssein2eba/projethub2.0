package tn.univ.model;

/** Represents a student project group and its related data. */
import java.time.LocalDateTime;
import java.util.*;
public class Groupe {
  private long id;
  private int numero;
  private LocalDateTime dateCreation;
  private List<Utilisateur> membres = new ArrayList<>();
  private Sujet sujet;
  private Livrable livrable;
  private List<Fonctionnalite> fonctionnalites = new ArrayList<>();
  private double progression;
  private java.math.BigDecimal note;
  private boolean rejoignable;
  public long getId() {
    return id;
  }
  public void setId(long v) {
    id = v;
  }
  public int getNumero() {
    return numero;
  }
  public void setNumero(int v) {
    numero = v;
  }
  public LocalDateTime getDateCreation() {
    return dateCreation;
  }
  public void setDateCreation(LocalDateTime v) {
    dateCreation = v;
  }
  public List<Utilisateur> getMembres() {
    return membres;
  }
  public void setMembres(List<Utilisateur> v) {
    membres = v;
  }
  public Sujet getSujet() {
    return sujet;
  }
  public void setSujet(Sujet v) {
    sujet = v;
  }
  public Livrable getLivrable() {
    return livrable;
  }
  public void setLivrable(Livrable v) {
    livrable = v;
  }
  public List<Fonctionnalite> getFonctionnalites() {
    return fonctionnalites;
  }
  public void setFonctionnalites(List<Fonctionnalite> v) {
    fonctionnalites = v;
  }
  public double getProgression() {
    return progression;
  }
  public void setProgression(double v) {
    progression = v;
  }
  public java.math.BigDecimal getNote() {
    return note;
  }
  public void setNote(java.math.BigDecimal v) {
    note = v;
  }
  public boolean isRejoignable() {
    return rejoignable;
  }
  public void setRejoignable(boolean v) {
    rejoignable = v;
  }
}

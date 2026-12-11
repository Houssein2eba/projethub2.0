package tn.univ.model;

/** Represents a teacher or a student account. */
public class Utilisateur {
  private long id;
  private String identifiantEtudiant, nom, prenom, email, motDePasseHash;
  private Role role;
  public Utilisateur() {}
  public Utilisateur(long id, String identifiant, String nom, String prenom, String email,
      String hash, Role role) {
    this.id = id;
    this.identifiantEtudiant = identifiant;
    this.nom = nom;
    this.prenom = prenom;
    this.email = email;
    this.motDePasseHash = hash;
    this.role = role;
  }
  public long getId() {
    return id;
  }
  public void setId(long v) {
    id = v;
  }
  public String getIdentifiantEtudiant() {
    return identifiantEtudiant;
  }
  public void setIdentifiantEtudiant(String v) {
    identifiantEtudiant = v;
  }
  public String getNom() {
    return nom;
  }
  public void setNom(String v) {
    nom = v;
  }
  public String getPrenom() {
    return prenom;
  }
  public void setPrenom(String v) {
    prenom = v;
  }
  public String getEmail() {
    return email;
  }
  public void setEmail(String v) {
    email = v;
  }
  public String getMotDePasseHash() {
    return motDePasseHash;
  }
  public void setMotDePasseHash(String v) {
    motDePasseHash = v;
  }
  public Role getRole() {
    return role;
  }
  public void setRole(Role v) {
    role = v;
  }
  public String getNomComplet() {
    return prenom + " " + nom;
  }
}

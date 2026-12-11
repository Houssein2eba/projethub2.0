package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import java.io.*;

/** Manages the student list for the teacher. */
@WebServlet(
    {"/enseignant/etudiants", "/enseignant/etudiants/ajouter", "/enseignant/etudiants/supprimer"})
public class EtudiantServlet extends HttpServlet {
  private final UtilisateurDAO dao = new UtilisateurDAO();
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    try {
      if (r.getServletPath().endsWith("ajouter")) {
        r.getRequestDispatcher("/WEB-INF/views/enseignant/ajouter-etudiant.jsp").forward(r, p);
        return;
      }
      r.setAttribute("etudiants", dao.listerEtudiants());
      r.getRequestDispatcher("/WEB-INF/views/enseignant/etudiants.jsp").forward(r, p);
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
  protected void doPost(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    try {
      if (r.getServletPath().endsWith("supprimer")) {
        dao.supprimerEtudiant(Long.parseLong(r.getParameter("id")));
      } else {
        Utilisateur u = new Utilisateur();
        u.setIdentifiantEtudiant(r.getParameter("identifiant"));
        u.setNom(r.getParameter("nom"));
        u.setPrenom(r.getParameter("prenom"));
        u.setEmail(r.getParameter("email"));
        dao.ajouterEtudiant(u, r.getParameter("password"));
      }
      p.sendRedirect(r.getContextPath() + "/enseignant/etudiants");
    } catch (Exception e) {
      r.getSession().setAttribute("flashError", e.getMessage());
      p.sendRedirect(r.getContextPath() + "/enseignant/etudiants");
    }
  }
}

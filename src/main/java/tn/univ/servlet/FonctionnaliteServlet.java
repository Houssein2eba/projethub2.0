package tn.univ.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.WebUtil;
import java.io.IOException;

/** Allows group members to manage their validated project's features. */
@WebServlet("/fonctionnalite")
public class FonctionnaliteServlet extends HttpServlet {
  private final GroupeDAO groupeDAO = new GroupeDAO();
  private final SujetDAO sujetDAO = new SujetDAO();
  private final FonctionnaliteDAO fonctionnaliteDAO = new FonctionnaliteDAO();

  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    Utilisateur user = WebUtil.user(request);
    if (user.getRole() != Role.ETUDIANT) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }
    try {
      long groupeId = groupeDAO.groupeIdEtudiant(user.getId()).orElseThrow(
          () -> new IllegalStateException("Vous devez appartenir a un groupe."));
      if (sujetDAO.parGroupe(groupeId).map(Sujet::getStatut).orElse(null) != StatutSujet.VALIDE)
        throw new IllegalStateException("Le suivi est disponible apres validation du sujet.");

      String action = request.getParameter("action");
      if ("ajouter".equals(action)) {
        fonctionnaliteDAO.ajouter(groupeId, nomRequis(request));
      } else if ("modifier".equals(action)) {
        fonctionnaliteDAO.modifier(WebUtil.longParam(request, "fonctionnaliteId"), groupeId,
            nomRequis(request), null);
      } else if ("terminer".equals(action)) {
        String valeur = request.getParameter("terminee");
        if (!"true".equals(valeur) && !"false".equals(valeur))
          throw new IllegalArgumentException("Etat de fonctionnalite invalide.");
        fonctionnaliteDAO.setTerminee(WebUtil.longParam(request, "fonctionnaliteId"), groupeId,
            Boolean.parseBoolean(valeur));
      } else if ("supprimer".equals(action)) {
        fonctionnaliteDAO.supprimer(WebUtil.longParam(request, "fonctionnaliteId"), groupeId);
      } else {
        throw new IllegalArgumentException("Action inconnue.");
      }
      request.getSession().setAttribute("flashSuccess", "Suivi du projet mis a jour.");
    } catch (Exception e) {
      request.getSession().setAttribute("flashError", e.getMessage());
    }
    response.sendRedirect(request.getContextPath() + "/etudiant/mon-groupe");
  }

  private String nomRequis(HttpServletRequest request) {
    String nom = WebUtil.clean(request.getParameter("nom"));
    if (nom.isEmpty() || nom.length() > 200)
      throw new IllegalArgumentException("La fonctionnalite doit contenir entre 1 et 200 caracteres.");
    return nom;
  }
}

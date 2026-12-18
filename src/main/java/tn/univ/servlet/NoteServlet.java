package tn.univ.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.univ.dao.GroupeDAO;
import tn.univ.dao.SujetDAO;
import tn.univ.model.*;
import tn.univ.util.ReglesProjet;
import tn.univ.util.WebUtil;
import java.io.IOException;
import java.math.BigDecimal;

/** Lets an authenticated teacher assign or update a group's project grade. */
@WebServlet("/note")
public class NoteServlet extends HttpServlet {
  private final GroupeDAO groupeDAO = new GroupeDAO();
  private final SujetDAO sujetDAO = new SujetDAO();

  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    Utilisateur user = WebUtil.user(request);
    try {
      ReglesProjet.verifierEnseignant(user.getRole());
    } catch (SecurityException e) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }
    try {
      long groupeId = WebUtil.longParam(request, "groupeId");
      if (sujetDAO.parGroupe(groupeId).map(Sujet::getStatut).orElse(null) != StatutSujet.VALIDE)
        throw new IllegalStateException("Une note ne peut etre attribuee qu'a un projet valide.");
      BigDecimal note = new BigDecimal(request.getParameter("note"));
      groupeDAO.noter(groupeId, note, user.getId());
      request.getSession().setAttribute("flashSuccess", "Note enregistree.");
    } catch (Exception e) {
      request.getSession().setAttribute("flashError", e.getMessage());
    }
    response.sendRedirect(request.getContextPath() + "/enseignant/dashboard");
  }
}

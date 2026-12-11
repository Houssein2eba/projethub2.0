package tn.univ.servlet;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.*;
import java.io.*;

/** Handles project-subject submission and teacher decisions. */
@WebServlet("/sujet")
public class SujetServlet extends HttpServlet {
  private final SujetDAO dao = new SujetDAO();
  private final GroupeDAO gdao = new GroupeDAO();
  protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
    Utilisateur u = WebUtil.user(r);
    try {
      if (u.getRole() == Role.ENSEIGNANT)
        dao.decision(Long.parseLong(r.getParameter("sujetId")),
            StatutSujet.valueOf(r.getParameter("statut")));
      else {
        long gid = gdao.groupeIdEtudiant(u.getId()).orElseThrow();
        dao.enregistrer(gid, WebUtil.clean(r.getParameter("titre")),
            WebUtil.clean(r.getParameter("description")));
      }
      r.getSession().setAttribute("flashSuccess", "Sujet enregistre.");
    } catch (Exception e) {
      r.getSession().setAttribute("flashError", e.getMessage());
    }
    p.sendRedirect(r.getContextPath()
        + (u.getRole() == Role.ENSEIGNANT ? "/enseignant/dashboard" : "/etudiant/mon-groupe"));
  }
}
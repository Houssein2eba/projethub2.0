package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.*;
import java.io.*;
import java.time.LocalDateTime;

/** Displays dashboards and executes group actions. */
@WebServlet({"/groupe", "/enseignant/dashboard", "/enseignant/parametres", "/enseignant/groupe",
    "/etudiant/dashboard", "/etudiant/groupes", "/etudiant/mon-groupe"})
public class GroupeServlet extends HttpServlet {
  private final GroupeDAO gdao = new GroupeDAO();
  private final SujetDAO sdao = new SujetDAO();
  private final LivrableDAO ldao = new LivrableDAO();
  private final FonctionnaliteDAO fdao = new FonctionnaliteDAO();
  private final ParametreDAO pdao = new ParametreDAO();
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    try {
      String path = r.getServletPath();
      if (path.equals("/groupe")) {
        Utilisateur user = WebUtil.user(r);
        p.sendRedirect(r.getContextPath()
            + (user.getRole() == Role.ENSEIGNANT ? "/enseignant/dashboard" : "/etudiant/dashboard"));
        return;
      }
      if (path.equals("/enseignant/parametres")) {
        r.setAttribute("max", gdao.maxMembres());
        r.setAttribute("dateLimite", pdao.dateLimiteSujets().orElse(null));
        view(r, p, "enseignant/parametres.jsp");
        return;
      }
      if (path.equals("/enseignant/groupe")) {
        long id = Long.parseLong(r.getParameter("id"));
        Groupe g = gdao.parId(id).orElseThrow();
        g.setSujet(sdao.parGroupe(id).orElse(null));
        g.setLivrable(ldao.parGroupe(id).orElse(null));
        enrichirProjet(g);
        r.setAttribute("groupe", g);
        view(r, p, "enseignant/details-groupe.jsp");
        return;
      }
      if (path.startsWith("/enseignant")) {
        var groupes = gdao.lister();
        for (Groupe groupe : groupes) {
          groupe.setSujet(sdao.parGroupe(groupe.getId()).orElse(null));
          enrichirProjet(groupe);
        }
        r.setAttribute("groupes", groupes);
        r.setAttribute("sujets", sdao.lister());
        r.setAttribute("dateLimite", pdao.dateLimiteSujets().orElse(null));
        view(r, p, "enseignant/dashboard.jsp");
        return;
      }
      Utilisateur u = WebUtil.user(r);
      var gid = gdao.groupeIdEtudiant(u.getId());
      if (path.endsWith("mon-groupe") && gid.isPresent()) {
        Groupe g = gdao.parId(gid.get()).orElseThrow();
        g.setSujet(sdao.parGroupe(g.getId()).orElse(null));
        g.setLivrable(ldao.parGroupe(g.getId()).orElse(null));
        enrichirProjet(g);
        r.setAttribute("groupe", g);
        r.setAttribute("dateLimite", pdao.dateLimiteSujets().orElse(null));
        r.setAttribute("delaiDepasse", delaiDepasse());
        view(r, p, "etudiant/mon-groupe.jsp");
        return;
      }
      r.setAttribute("groupeId", gid.orElse(null));
      var groupes = gdao.lister();
      boolean groupeActuelValide = false;
      if (path.endsWith("groupes")) {
        int max = gdao.maxMembres();
        for (Groupe groupe : groupes) {
          groupe.setSujet(sdao.parGroupe(groupe.getId()).orElse(null));
          boolean sujetValide = groupe.getSujet() != null
              && groupe.getSujet().getStatut() == StatutSujet.VALIDE;
          groupe.setRejoignable(groupe.getMembres().size() < max && !sujetValide);
          if (gid.isPresent() && gid.get() == groupe.getId())
            groupeActuelValide = sujetValide;
        }
      }
      r.setAttribute("groupes", groupes);
      r.setAttribute("groupeActuelValide", groupeActuelValide);
      r.setAttribute("max", gdao.maxMembres());
      r.setAttribute("dateLimite", pdao.dateLimiteSujets().orElse(null));
      r.setAttribute("delaiDepasse", delaiDepasse());
      if (gid.isPresent() && !path.endsWith("groupes")) {
        Groupe groupe = gdao.parId(gid.get()).orElseThrow();
        groupe.setSujet(sdao.parGroupe(groupe.getId()).orElse(null));
        enrichirProjet(groupe);
        r.setAttribute("groupe", groupe);
      }
      view(r, p, path.endsWith("groupes") ? "etudiant/groupes.jsp" : "etudiant/dashboard.jsp");
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
  protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
    Utilisateur u = WebUtil.user(r);
    String a = r.getParameter("action");
    boolean adhesionReussie = false;
    try {
      if (u.getRole() == Role.ENSEIGNANT) {
        if ("max".equals(a))
          gdao.changerMax(Integer.parseInt(r.getParameter("max")));
        else if ("dateLimite".equals(a)) {
          String date = WebUtil.clean(r.getParameter("dateLimite"));
          pdao.changerDateLimite(date.isEmpty() ? null : LocalDateTime.parse(date));
        } else {
          p.sendError(HttpServletResponse.SC_FORBIDDEN);
          return;
        }
      } else if ("creer".equals(a))
        gdao.creer(u.getId());
      else if ("rejoindre".equals(a)) {
        gdao.rejoindre(u.getId(), Long.parseLong(r.getParameter("groupeId")));
        adhesionReussie = true;
      } else if ("quitter".equals(a))
        gdao.quitter(u.getId());
      else {
        p.sendError(HttpServletResponse.SC_FORBIDDEN);
        return;
      }
      r.getSession().setAttribute("flashSuccess", "Operation terminee.");
    } catch (Exception e) {
      r.getSession().setAttribute("flashError", e.getMessage());
    }
    String destination = u.getRole() == Role.ENSEIGNANT
        ? "/enseignant/parametres"
        : adhesionReussie ? "/etudiant/mon-groupe"
        : "rejoindre".equals(a) ? "/etudiant/groupes" : "/etudiant/dashboard";
    p.sendRedirect(r.getContextPath() + destination);
  }
  private void enrichirProjet(Groupe groupe) throws Exception {
    if (groupe.getSujet() != null && groupe.getSujet().getStatut() == StatutSujet.VALIDE) {
      groupe.setFonctionnalites(fdao.parGroupe(groupe.getId()));
      groupe.setProgression(fdao.progression(groupe.getId()));
    }
  }
  private boolean delaiDepasse() throws Exception {
    return pdao.delaiSujetsDepasse();
  }
  private void view(HttpServletRequest r, HttpServletResponse p, String v)
      throws ServletException, IOException {
    r.getRequestDispatcher("/WEB-INF/views/" + v).forward(r, p);
  }
}

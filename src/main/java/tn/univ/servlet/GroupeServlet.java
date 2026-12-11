package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.*;
import java.io.*;

/** Displays dashboards and executes group actions. */
@WebServlet({"/groupe", "/enseignant/dashboard", "/enseignant/parametres", "/enseignant/groupe",
    "/etudiant/dashboard", "/etudiant/groupes", "/etudiant/mon-groupe"})
public class GroupeServlet extends HttpServlet {
  private final GroupeDAO gdao = new GroupeDAO();
  private final SujetDAO sdao = new SujetDAO();
  private final LivrableDAO ldao = new LivrableDAO();
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    try {
      String path = r.getServletPath();
      if (path.equals("/enseignant/parametres")) {
        r.setAttribute("max", gdao.maxMembres());
        view(r, p, "enseignant/parametres.jsp");
        return;
      }
      if (path.equals("/enseignant/groupe")) {
        long id = Long.parseLong(r.getParameter("id"));
        Groupe g = gdao.parId(id).orElseThrow();
        g.setSujet(sdao.parGroupe(id).orElse(null));
        g.setLivrable(ldao.parGroupe(id).orElse(null));
        r.setAttribute("groupe", g);
        view(r, p, "enseignant/details-groupe.jsp");
        return;
      }
      if (path.startsWith("/enseignant")) {
        r.setAttribute("groupes", gdao.lister());
        r.setAttribute("sujets", sdao.lister());
        view(r, p, "enseignant/dashboard.jsp");
        return;
      }
      Utilisateur u = WebUtil.user(r);
      var gid = gdao.groupeIdEtudiant(u.getId());
      if (path.endsWith("mon-groupe") && gid.isPresent()) {
        Groupe g = gdao.parId(gid.get()).orElseThrow();
        g.setSujet(sdao.parGroupe(g.getId()).orElse(null));
        g.setLivrable(ldao.parGroupe(g.getId()).orElse(null));
        r.setAttribute("groupe", g);
        view(r, p, "etudiant/mon-groupe.jsp");
        return;
      }
      r.setAttribute("groupeId", gid.orElse(null));
      r.setAttribute("groupes", gdao.lister());
      r.setAttribute("max", gdao.maxMembres());
      view(r, p, path.endsWith("groupes") ? "etudiant/groupes.jsp" : "etudiant/dashboard.jsp");
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
  protected void doPost(HttpServletRequest r, HttpServletResponse p) throws IOException {
    Utilisateur u = WebUtil.user(r);
    String a = r.getParameter("action");
    try {
      if ("creer".equals(a))
        gdao.creer(u.getId());
      else if ("rejoindre".equals(a))
        gdao.rejoindre(u.getId(), Long.parseLong(r.getParameter("groupeId")));
      else if ("quitter".equals(a))
        gdao.quitter(u.getId());
      else if ("max".equals(a))
        gdao.changerMax(Integer.parseInt(r.getParameter("max")));
      r.getSession().setAttribute("flashSuccess", "Operation terminee.");
    } catch (Exception e) {
      r.getSession().setAttribute("flashError", e.getMessage());
    }
    p.sendRedirect(r.getContextPath()
        + (u.getRole() == Role.ENSEIGNANT ? "/enseignant/parametres" : "/etudiant/dashboard"));
  }
  private void view(HttpServletRequest r, HttpServletResponse p, String v)
      throws ServletException, IOException {
    r.getRequestDispatcher("/WEB-INF/views/" + v).forward(r, p);
  }
}

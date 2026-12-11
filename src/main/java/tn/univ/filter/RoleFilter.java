package tn.univ.filter;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.model.*;
import java.io.*;

/** Prevents a student from opening teacher pages and vice versa. */
@WebFilter(urlPatterns = {"/enseignant/*", "/etudiant/*"})
public class RoleFilter implements Filter {
  public void doFilter(ServletRequest q, ServletResponse s, FilterChain c)
      throws IOException, ServletException {
    HttpServletRequest r = (HttpServletRequest) q;
    HttpServletResponse p = (HttpServletResponse) s;
    Utilisateur u = (Utilisateur) r.getSession().getAttribute("user");
    String path = r.getRequestURI();
    if (u == null || (path.contains("/enseignant/") && u.getRole() != Role.ENSEIGNANT)
        || (path.contains("/etudiant/") && u.getRole() != Role.ETUDIANT)) {
      p.sendError(403);
      return;
    }
    c.doFilter(q, s);
  }
}
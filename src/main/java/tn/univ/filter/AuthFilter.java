package tn.univ.filter;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;

/** Prevents access to protected pages when no user is logged in. */
@WebFilter(
    urlPatterns = {"/enseignant/*", "/etudiant/*", "/groupe", "/sujet", "/livrable", "/rapport",
        "/fonctionnalite", "/note"})
public class AuthFilter implements Filter {
  public void doFilter(ServletRequest q, ServletResponse s, FilterChain c)
      throws IOException, ServletException {
    HttpServletRequest r = (HttpServletRequest) q;
    HttpServletResponse p = (HttpServletResponse) s;
    if (r.getSession(false) == null || r.getSession(false).getAttribute("user") == null) {
      p.sendRedirect(r.getContextPath() + "/login");
      return;
    }
    c.doFilter(q, s);
  }
}
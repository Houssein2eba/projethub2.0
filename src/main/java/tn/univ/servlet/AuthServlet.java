package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.*;
import java.io.*;

/** Handles login and logout. */
@WebServlet({"/login", "/logout"})
public class AuthServlet extends HttpServlet {
  private final UtilisateurDAO dao = new UtilisateurDAO();
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    if (r.getServletPath().equals("/logout")) {
      r.getSession().invalidate();
      p.sendRedirect(r.getContextPath() + "/login");
    } else
      r.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(r, p);
  }
  protected void doPost(HttpServletRequest r, HttpServletResponse p)
      throws ServletException, IOException {
    try {
      Utilisateur u = dao.parEmail(WebUtil.clean(r.getParameter("email"))).orElse(null);
      if (u == null || !PasswordUtil.verify(r.getParameter("password"), u.getMotDePasseHash())) {
        r.setAttribute("error", "Email ou mot de passe incorrect.");
        doGet(r, p);
        return;
      }
      r.getSession().setAttribute("user", u);
      p.sendRedirect(r.getContextPath()
          + (u.getRole() == Role.ENSEIGNANT ? "/enseignant/dashboard" : "/etudiant/dashboard"));
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}

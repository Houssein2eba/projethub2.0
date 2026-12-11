package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import tn.univ.model.*;
import tn.univ.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Saves the GitHub link and PDF report of a validated project. */
@WebServlet("/livrable")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 12 * 1024 * 1024)
public class LivrableServlet extends HttpServlet {
  private final GroupeDAO gdao = new GroupeDAO();
  private final SujetDAO sdao = new SujetDAO();
  private final LivrableDAO ldao = new LivrableDAO();
  protected void doPost(HttpServletRequest r, HttpServletResponse p)
      throws IOException, ServletException {
    Utilisateur u = WebUtil.user(r);
    try {
      long gid = gdao.groupeIdEtudiant(u.getId()).orElseThrow();
      if (sdao.parGroupe(gid).map(Sujet::getStatut).orElse(null) != StatutSujet.VALIDE)
        throw new IllegalStateException("Le sujet doit etre valide.");
      Part part = r.getPart("rapport");
      String saved = null;
      if (part != null && part.getSize() > 0) {
        String name = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        if (!name.toLowerCase(Locale.ROOT).endsWith(".pdf"))
          throw new IllegalArgumentException("Le rapport doit etre un PDF.");
        Path dir = Paths.get(System.getProperty("user.home"), "gestion-projets-files");
        Files.createDirectories(dir);
        Path file = dir.resolve("groupe-" + gid + "-rapport.pdf");
        try (InputStream in = part.getInputStream()) {
          Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
        }
        saved = file.toString();
      }
      ldao.enregistrer(gid, saved, WebUtil.clean(r.getParameter("github")));
      r.getSession().setAttribute("flashSuccess", "Livrables enregistres.");
    } catch (Exception e) {
      r.getSession().setAttribute("flashError", e.getMessage());
    }
    p.sendRedirect(r.getContextPath() + "/etudiant/mon-groupe");
  }
}

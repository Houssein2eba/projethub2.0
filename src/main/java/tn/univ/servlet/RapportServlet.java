package tn.univ.servlet;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import tn.univ.dao.*;
import java.io.*;
import java.nio.file.*;

/** Sends a stored PDF report to the browser. */
@WebServlet("/rapport")
public class RapportServlet extends HttpServlet {
  private final LivrableDAO dao = new LivrableDAO();
  protected void doGet(HttpServletRequest r, HttpServletResponse p)
      throws IOException, ServletException {
    try {
      long gid = Long.parseLong(r.getParameter("groupeId"));
      String f = dao.parGroupe(gid).orElseThrow().getCheminRapport();
      if (f == null) {
        p.sendError(404);
        return;
      }
      Path path = Paths.get(f);
      p.setContentType("application/pdf");
      p.setHeader("Content-Disposition", "inline; filename=rapport-groupe-" + gid + ".pdf");
      Files.copy(path, p.getOutputStream());
    } catch (Exception e) {
      throw new ServletException(e);
    }
  }
}
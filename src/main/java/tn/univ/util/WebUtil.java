package tn.univ.util;
import jakarta.servlet.http.*;
import tn.univ.model.*;

/** Small helpers shared by the servlet classes. */
public final class WebUtil {
  private WebUtil() {}

  /** Returns the connected user stored in the HTTP session. */
  public static Utilisateur user(HttpServletRequest r) {
    return (Utilisateur) r.getSession().getAttribute("user");
  }

  /** Reads and converts a numeric request parameter. */
  public static long longParam(HttpServletRequest r, String n) {
    return Long.parseLong(r.getParameter(n));
  }

  /** Removes harmless surrounding spaces and safely handles a missing value. */
  public static String clean(String s) {
    return s == null ? "" : s.trim();
  }
}
package tn.univ.filter;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import java.io.*;

/** Applies UTF-8 to every request and response. */
@WebFilter("/*")
public class EncodingFilter implements Filter {
  public void doFilter(ServletRequest r, ServletResponse s, FilterChain c)
      throws IOException, ServletException {
    r.setCharacterEncoding("UTF-8");
    s.setCharacterEncoding("UTF-8");
    c.doFilter(r, s);
  }
}
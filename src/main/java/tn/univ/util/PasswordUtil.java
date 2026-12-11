package tn.univ.util;
import org.mindrot.jbcrypt.BCrypt;

/** BCrypt password hashing and verification. */
public final class PasswordUtil {
  private PasswordUtil() {}

  /** Creates a new secure BCrypt hash. */
  public static String hash(String p) {
    return BCrypt.hashpw(p, BCrypt.gensalt(12));
  }

  /** Returns false if the password is wrong or the stored hash is invalid. */
  public static boolean verify(String p, String h) {
    try {
      return BCrypt.checkpw(p, h);
    } catch (Exception e) {
      return false;
    }
  }
}
package ro.calitateaapei.user;

import java.util.Locale;

public final class Emails {

  private Emails() {}

  /** The stored and compared form of an email: trimmed, lower case (D-005). */
  public static String normalize(String email) {
    return email.strip().toLowerCase(Locale.ROOT);
  }
}

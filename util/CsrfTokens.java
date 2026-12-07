package util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import jakarta.servlet.http.HttpSession;

/** Creates and checks unpredictable CSRF tokens for authenticated sessions. */
public final class CsrfTokens {
    private static final String SESSION_KEY = CsrfTokens.class.getName() + ".token";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfTokens() {}

    public static String getOrCreate(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(SESSION_KEY);
            if (token == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute(SESSION_KEY, token);
            }
            return token;
        }
    }

    public static boolean isValid(HttpSession session, String submittedToken) {
        if (session == null || submittedToken == null) return false;
        Object stored = session.getAttribute(SESSION_KEY);
        if (!(stored instanceof String token)) return false;
        return MessageDigest.isEqual(token.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                submittedToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}

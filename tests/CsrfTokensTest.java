package tests;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import util.CsrfTokens;

/** Checks session binding, reuse, and rejection behavior for CSRF tokens. */
public final class CsrfTokensTest {
    private CsrfTokensTest() {}

    public static void main(String[] args) {
        HttpSession firstSession = session();
        HttpSession secondSession = session();
        String firstToken = CsrfTokens.getOrCreate(firstSession);
        String secondToken = CsrfTokens.getOrCreate(secondSession);

        check(firstToken.equals(CsrfTokens.getOrCreate(firstSession)),
                "one session reuses its token");
        check(!firstToken.equals(secondToken), "different sessions receive different tokens");
        check(CsrfTokens.isValid(firstSession, firstToken), "matching token is accepted");
        check(!CsrfTokens.isValid(firstSession, secondToken), "another session token is rejected");
        check(!CsrfTokens.isValid(firstSession, "invalid"), "invalid token is rejected");
        check(!CsrfTokens.isValid(firstSession, null), "missing token is rejected");
        check(!CsrfTokens.isValid(null, firstToken), "missing session is rejected");
        System.out.println("CsrfTokens checks passed: 7");
    }

    private static HttpSession session() {
        Map<String, Object> attributes = new HashMap<>();
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getAttribute" -> attributes.get(args[0]);
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    case "removeAttribute" -> {
                        attributes.remove(args[0]);
                        yield null;
                    }
                    case "toString" -> "TestHttpSession";
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0d;
        if (type == float.class) return 0f;
        if (type == short.class) return (short) 0;
        if (type == byte.class) return (byte) 0;
        if (type == char.class) return '\0';
        return null;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("Failed: " + message);
    }
}

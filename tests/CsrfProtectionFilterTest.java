package tests;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.CsrfProtectionFilter;
import util.CsrfTokens;

/** Verifies that the request filter blocks unsafe POSTs without a valid token. */
public final class CsrfProtectionFilterTest {
    private CsrfProtectionFilterTest() {}

    public static void main(String[] args) throws Exception {
        int checks = 0;
        HttpSession session = session();
        String token = CsrfTokens.getOrCreate(session);

        Result valid = apply("POST", "/my-profile", session, token);
        check(valid.status == 0 && valid.chainCalls == 1, "valid POST reaches the servlet");
        checks++;

        Result missing = apply("POST", "/my-profile", session, null);
        check(missing.status == HttpServletResponse.SC_FORBIDDEN && missing.chainCalls == 0,
                "POST without a token is blocked");
        checks++;

        Result wrong = apply("POST", "/admin", session, "wrong-token");
        check(wrong.status == HttpServletResponse.SC_FORBIDDEN && wrong.chainCalls == 0,
                "POST with a wrong token is blocked");
        checks++;

        Result safeMethod = apply("GET", "/my-profile", session, null);
        check(safeMethod.status == 0 && safeMethod.chainCalls == 1,
                "GET requests continue without a form token");
        checks++;

        System.out.println("CsrfProtectionFilter checks passed: " + checks);
    }

    private static Result apply(String method, String path, HttpSession session, String token)
            throws Exception {
        Result result = new Result();
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, called, args) -> switch (called.getName()) {
                    case "getMethod" -> method;
                    case "getServletPath" -> path;
                    case "getSession" -> session;
                    case "getParameter" -> "csrfToken".equals(args[0]) ? token : null;
                    case "toString" -> "TestHttpServletRequest";
                    default -> defaultValue(called.getReturnType());
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, called, args) -> {
                    if ("sendError".equals(called.getName())) {
                        result.status = (Integer) args[0];
                    }
                    if ("toString".equals(called.getName())) return "TestHttpServletResponse";
                    return defaultValue(called.getReturnType());
                });
        AtomicInteger chainCalls = new AtomicInteger();
        FilterChain chain = (ServletRequest req, ServletResponse res) -> chainCalls.incrementAndGet();
        new CsrfProtectionFilter().doFilter(request, response, chain);
        result.chainCalls = chainCalls.get();
        return result;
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

    private static final class Result {
        private int status;
        private int chainCalls;
    }
}

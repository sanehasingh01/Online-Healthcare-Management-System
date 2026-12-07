package util;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Rejects cross-site submissions to authenticated state-changing routes. */
@WebFilter("/*")
public class CsrfProtectionFilter implements Filter {
    @Override
    public void doFilter(jakarta.servlet.ServletRequest request,
                         jakarta.servlet.ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        if (!"POST".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        if (!CsrfTokens.isValid(session, httpRequest.getParameter("csrfToken"))) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "The form expired. Reload the page and try again.");
            return;
        }
        chain.doFilter(request, response);
    }
}

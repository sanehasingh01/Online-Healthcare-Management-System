import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.CsrfTokens;

/** Shows a confirmation page on GET and invalidates the session on protected POST. */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Integer)) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        String contextPath = request.getContextPath();
        String role = String.valueOf(session.getAttribute("userRole"));
        String dashboard = switch (role) {
            case "admin" -> "/admin-dashboard.html";
            case "doctor" -> "/doctor-dashboard.html";
            case "patient" -> "/patient-dashboard.html";
            default -> "/index.html";
        };

        response.setHeader("Cache-Control", "no-store");
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.write("<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\">");
        out.write("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">");
        out.write("<title>Confirm log out | MedCare</title><link rel=\"stylesheet\" href=\"");
        out.write(escape(contextPath + "/style.css"));
        out.write("\"></head><body><main class=\"dashboard\"><section class=\"welcome\">");
        out.write("<h1>Log out of MedCare?</h1>");
        out.write("<p>Your session will end on this device.</p>");
        out.write("<form method=\"post\" action=\"");
        out.write(escape(contextPath + "/logout"));
        out.write("\"><input type=\"hidden\" name=\"csrfToken\" value=\"");
        out.write(escape(CsrfTokens.getOrCreate(session)));
        out.write("\"><button class=\"btn\" type=\"submit\">Log out</button></form>");
        out.write("<a class=\"btn\" href=\"");
        out.write(escape(contextPath + dashboard));
        out.write("\">Cancel</a></section></main></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        response.sendRedirect(request.getContextPath() + "/login.html");
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}

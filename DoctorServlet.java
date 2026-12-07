import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Keeps the legacy doctor route behind the same role check as the dashboard. */
@WebServlet("/doctor")
public class DoctorServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"doctor".equals(session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=loginrequired");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/doctor-dashboard.html");
    }
}

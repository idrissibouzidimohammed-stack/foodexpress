package ma.ensam.foodexpress.core.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.foodexpress.core.ejb.DashboardAndAdminServiceBean;
import ma.ensam.foodexpress.core.ejb.ReferenceCacheBean;
import ma.ensam.foodexpress.core.ejb.RestaurantSearchService;

import java.io.IOException;

@WebServlet(urlPatterns = {"/index", "/restaurants", "/dashboard", "/tracking", "/login"})
public class HomeServlet extends HttpServlet {

    @Inject
    private RestaurantSearchService searchService;

    @Inject
    private ReferenceCacheBean cache;

    @Inject
    private DashboardAndAdminServiceBean dashboardService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String lang = req.getParameter("lang");
        if ("en".equals(lang) || "fr".equals(lang)) {
            req.getSession(true).setAttribute("userLocale", lang);
        }
        String path = req.getServletPath();
        switch (path) {
            case "/restaurants" -> {
                String cuisine = req.getParameter("cuisine");
                String zone = req.getParameter("zone");
                req.setAttribute("result", searchService.search(cuisine, zone, null, null, null, 0, 30));
                req.setAttribute("cuisines", cache.getCuisines());
                req.setAttribute("zones", cache.getZones());
                req.getRequestDispatcher("/WEB-INF/views/restaurants.jsp").forward(req, resp);
            }
            case "/dashboard" -> {
                req.setAttribute("clerkPublishableKey", System.getenv().getOrDefault("CLERK_PUBLISHABLE_KEY", ""));
                req.setAttribute("clerkFrontendApiUrl", System.getenv().getOrDefault("CLERK_FRONTEND_API_URL", ""));
                req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
            }
            case "/tracking" -> req.getRequestDispatcher("/WEB-INF/views/tracking.jsp").forward(req, resp);
            case "/login" -> {
                req.setAttribute("clerkPublishableKey", System.getenv().getOrDefault("CLERK_PUBLISHABLE_KEY", ""));
                req.setAttribute("clerkFrontendApiUrl", System.getenv().getOrDefault("CLERK_FRONTEND_API_URL", ""));
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            }
            default -> {
                req.setAttribute("kpis", dashboardService.computeKpis());
                req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
            }
        }
    }
}

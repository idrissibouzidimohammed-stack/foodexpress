package ma.ensam.foodexpress.core.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

@WebListener
public class AppLifecycleListener implements ServletContextListener {
    private static final Logger LOG = LoggerFactory.getLogger(AppLifecycleListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String uploadDir = System.getenv().getOrDefault("UPLOAD_DIR", "/var/foodexpress/uploads");
        try {
            Files.createDirectories(Path.of(uploadDir));
            LOG.info("FoodExpress Core initialized. Secure upload directory ready: {}", uploadDir);
        } catch (Exception ex) {
            LOG.warn("Could not initialize upload dir {}: {}", uploadDir, ex.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("FoodExpress Core shutting down gracefully.");
    }
}

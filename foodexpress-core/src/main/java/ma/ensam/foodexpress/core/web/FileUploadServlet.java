package ma.ensam.foodexpress.core.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import jakarta.transaction.Transactional;
import ma.ensam.foodexpress.core.domain.UploadedDocument;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * F-04 / S-15: Secure multipart file upload.
 * - Max 10 MB
 * - Magic-byte MIME verification (PDF, JPG, PNG only)
 * - Random UUID filename
 * - Stored outside webroot
 */
@WebServlet("/upload")
@MultipartConfig(maxFileSize = 10485760, maxRequestSize = 11534336)
public class FileUploadServlet extends HttpServlet {
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final Map<String, String> ALLOWED_EXT = Map.of(
            "application/pdf", ".pdf",
            "image/jpeg", ".jpg",
            "image/png", ".png"
    );

    @PersistenceContext(unitName = "foodexpressPU")
    private EntityManager em;

    @Override
    @Transactional
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Part filePart = req.getPart("file");
        if (filePart == null || filePart.getSize() == 0 || filePart.getSize() > MAX_BYTES) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "F-04: Fichier manquant ou > 10 Mo");
            return;
        }
        String detectedMime;
        try (InputStream probe = filePart.getInputStream()) {
            byte[] header = probe.readNBytes(8);
            detectedMime = detectMimeByMagicBytes(header);
        }
        if (detectedMime == null || !ALLOWED_EXT.containsKey(detectedMime)) {
            resp.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "S-15: Type MIME reel non autorise (PDF, JPG, PNG uniquement)");
            return;
        }
        String storedName = UUID.randomUUID() + ALLOWED_EXT.get(detectedMime);
        Path dir = Path.of(System.getenv().getOrDefault("UPLOAD_DIR", "/var/foodexpress/uploads"));
        Files.createDirectories(dir);
        Path target = dir.resolve(storedName).normalize();
        if (!target.startsWith(dir.normalize())) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Chemin invalide");
            return;
        }
        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        UploadedDocument doc = new UploadedDocument();
        doc.setDocumentType(req.getParameter("docType") != null ? req.getParameter("docType") : "DISH_PHOTO");
        doc.setOwnerEntityId(req.getParameter("ownerId") != null ? req.getParameter("ownerId") : "0");
        doc.setOriginalFileName(Path.of(filePart.getSubmittedFileName()).getFileName().toString());
        doc.setStoredFileName(storedName);
        doc.setMimeType(detectedMime);
        doc.setFileSizeBytes(filePart.getSize());
        em.persist(doc);

        resp.setContentType("application/json");
        resp.getWriter().write("{\"id\":" + doc.getId() + ",\"storedFileName\":\"" + storedName + "\",\"mimeType\":\"" + detectedMime + "\"}");
    }

    static String detectMimeByMagicBytes(byte[] h) {
        if (h.length >= 4 && h[0] == '%' && h[1] == 'P' && h[2] == 'D' && h[3] == 'F') return "application/pdf";
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G'
                && h[4] == 0x0D && h[5] == 0x0A && h[6] == 0x1A && h[7] == 0x0A) return "image/png";
        return null;
    }
}

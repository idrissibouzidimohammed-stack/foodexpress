package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * F-04 / S-15: Uploaded dish photos, licences and hygiene certificates metadata.
 * Actual files stored outside webroot with random UUID filenames and MIME validation.
 */
@Entity
@Table(name = "uploaded_documents")
public class UploadedDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 40, nullable = false)
    private String documentType; // DISH_PHOTO, LICENCE, HYGIENE_CERT

    @Column(length = 80, nullable = false)
    private String ownerEntityId;

    @Column(length = 120, nullable = false)
    private String storedFileName;

    @Column(length = 180, nullable = false)
    private String originalFileName;

    @Column(length = 80, nullable = false)
    private String mimeType;

    private long fileSizeBytes;

    @Column(nullable = false, updatable = false)
    private Instant uploadedAt;

    @PrePersist
    void onCreate() {
        if (this.uploadedAt == null) this.uploadedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getOwnerEntityId() { return ownerEntityId; }
    public void setOwnerEntityId(String ownerEntityId) { this.ownerEntityId = ownerEntityId; }
    public String getStoredFileName() { return storedFileName; }
    public void setStoredFileName(String storedFileName) { this.storedFileName = storedFileName; }
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public Instant getUploadedAt() { return uploadedAt; }
}

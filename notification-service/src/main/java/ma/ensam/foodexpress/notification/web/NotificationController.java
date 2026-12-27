package ma.ensam.foodexpress.notification.web;

import ma.ensam.foodexpress.notification.domain.NotificationDocument;
import ma.ensam.foodexpress.notification.repo.NotificationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<NotificationDocument> byUser(@RequestParam String userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PatchMapping("/{id}/read")
    public NotificationDocument markRead(@PathVariable String id) {
        NotificationDocument doc = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification introuvable"));
        doc.setRead(true);
        return repo.save(doc);
    }
}

package ma.ensam.foodexpress.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ma.ensam.foodexpress.contracts.constants.MessagingConstants;
import ma.ensam.foodexpress.contracts.events.DomainEvent;
import ma.ensam.foodexpress.notification.domain.NotificationDocument;
import ma.ensam.foodexpress.notification.repo.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * F-25..F-27: Consumes JMS business events from topic {@code evenements},
 * dispatches email via MailHog, simulates SMS, and stores read/unread history in MongoDB.
 */
@Service
public class NotificationDispatcherService {
    private static final Logger LOG = LoggerFactory.getLogger(NotificationDispatcherService.class);
    private static final ObjectMapper MAPPER = new ObjectMapper().registerModule(new JavaTimeModule());

    private final NotificationRepository repo;
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public NotificationDispatcherService(NotificationRepository repo,
                                         JavaMailSender mailSender,
                                         @Value("${smtp.from:noreply@foodexpress.local}") String fromAddress) {
        this.repo = repo;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @JmsListener(destination = MessagingConstants.TOPIC_EVENEMENTS)
    public void onDomainEvent(String json) {
        try {
            DomainEvent evt = MAPPER.readValue(json, DomainEvent.class);
            NotificationDocument doc = new NotificationDocument();
            doc.setUserId(evt.targetUserId() != null ? evt.targetUserId() : "broadcast");
            doc.setEventType(evt.eventType());
            doc.setChannel("IN_APP+EMAIL+SMS");
            doc.setMessage("Evenement " + evt.eventType() + " pour #" + evt.aggregateId());
            doc.setMetadata(evt.payload());
            repo.save(doc);

            // Email via MailHog
            sendEmailQuietly(doc.getUserId(), "[FoodExpress] " + evt.eventType(), doc.getMessage());
            // Simulated SMS
            LOG.info("[SMS SIMULE] to={} msg={}", doc.getUserId(), doc.getMessage());
        } catch (Exception ex) {
            LOG.error("Failed to process notification event", ex);
        }
    }

    private void sendEmailQuietly(String to, String subject, String body) {
        try {
            if (to == null || !to.contains("@")) return;
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            LOG.warn("MailHog SMTP unreachable: {}", ex.getMessage());
        }
    }
}

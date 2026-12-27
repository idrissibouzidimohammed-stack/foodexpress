package ma.ensam.foodexpress.payment.web;

import jakarta.validation.Valid;
import ma.ensam.foodexpress.contracts.dto.PaymentRequestDto;
import ma.ensam.foodexpress.contracts.dto.PaymentResponseDto;
import ma.ensam.foodexpress.payment.domain.Payment;
import ma.ensam.foodexpress.payment.repo.PaymentRepository;
import ma.ensam.foodexpress.payment.service.PaymentProcessingService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentProcessingService service;
    private final PaymentRepository repo;

    public PaymentController(PaymentProcessingService service, PaymentRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDto> pay(@Valid @RequestBody PaymentRequestDto req) {
        return ResponseEntity.status(201).body(service.processPayment(req));
    }

    @GetMapping
    public List<Payment> list() {
        return repo.findAll();
    }

    /** F-24: PDF receipt generation */
    @GetMapping("/{id}/receipt")
    public ResponseEntity<byte[]> receipt(@PathVariable Long id) throws IOException {
        Payment p = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Paiement introuvable"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                cs.newLineAtOffset(50, 740);
                cs.showText("FoodExpress - Recu de Paiement #" + p.getId());
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(0, -25); cs.showText("Commande: " + p.getOrderId());
                cs.newLineAtOffset(0, -20); cs.showText("Total: " + p.getTotalAmount() + " MAD");
                cs.newLineAtOffset(0, -20); cs.showText("Commission: " + p.getCommissionAmount() + " MAD");
                cs.newLineAtOffset(0, -20); cs.showText("Part Restaurant: " + p.getRestaurantShare() + " MAD");
                cs.newLineAtOffset(0, -20); cs.showText("Part Livreur: " + p.getCourierShare() + " MAD");
                cs.newLineAtOffset(0, -20); cs.showText("Statut: " + p.getStatus());
                cs.newLineAtOffset(0, -20); cs.showText("Reference PSP: " + p.getProviderReference());
                cs.endText();
            }
            doc.save(out);
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"receipt-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }
}

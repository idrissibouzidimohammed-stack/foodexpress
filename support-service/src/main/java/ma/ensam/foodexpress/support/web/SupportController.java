package ma.ensam.foodexpress.support.web;

import jakarta.validation.Valid;
import ma.ensam.foodexpress.contracts.dto.ClaimMessageDto;
import ma.ensam.foodexpress.contracts.enums.ClaimStatus;
import ma.ensam.foodexpress.support.domain.Claim;
import ma.ensam.foodexpress.support.repo.ClaimRepository;
import ma.ensam.foodexpress.support.service.SupportClaimService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/claims")
public class SupportController {
    private final SupportClaimService service;
    private final ClaimRepository repo;

    public SupportController(SupportClaimService service, ClaimRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @GetMapping
    public List<Claim> all() {
        return repo.findAll();
    }

    @PostMapping
    public ResponseEntity<Claim> create(@Valid @RequestBody ClaimMessageDto dto) {
        return ResponseEntity.status(201).body(service.registerClaim(dto));
    }

    @PatchMapping("/{id}/status")
    public Claim updateStatus(@PathVariable Long id,
                              @RequestParam ClaimStatus status,
                              @RequestParam(required = false) BigDecimal refundAmount) {
        return service.transition(id, status, refundAmount);
    }
}

package org.example.plateformegestiondentreprise.commande.restcontrollers;

import java.util.List;
import org.example.plateformegestiondentreprise.commande.dtos.OrderSummaryResponse;
import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeRequest;
import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeResponse;
import org.example.plateformegestiondentreprise.commande.services.CommandeService;
import org.example.plateformegestiondentreprise.commande.services.OrderQueryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final OrderQueryService orderQueryService;

    public CommandeController(CommandeService commandeService, OrderQueryService orderQueryService) {
        this.commandeService = commandeService;
        this.orderQueryService = orderQueryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<OrderSummaryResponse> findOrders() {
        return orderQueryService.findOrders();
    }

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "commande-public-ok";
    }

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    public String pingAdmin() {
        return "commande-admin-ok";
    }

    @PostMapping("/verification-stock")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public VerificationCommandeResponse verifierStock(@Valid @RequestBody VerificationCommandeRequest demande) {
        return commandeService.verifier(demande);
    }
}

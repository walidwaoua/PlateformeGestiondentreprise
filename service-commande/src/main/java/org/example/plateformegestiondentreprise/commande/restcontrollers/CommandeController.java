package org.example.plateformegestiondentreprise.commande.restcontrollers;

import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeRequest;
import org.example.plateformegestiondentreprise.commande.dtos.VerificationCommandeResponse;
import org.example.plateformegestiondentreprise.commande.services.CommandeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping("/verification-stock")
    public VerificationCommandeResponse verifierStock(@Valid @RequestBody VerificationCommandeRequest demande) {
        return commandeService.verifier(demande);
    }
}

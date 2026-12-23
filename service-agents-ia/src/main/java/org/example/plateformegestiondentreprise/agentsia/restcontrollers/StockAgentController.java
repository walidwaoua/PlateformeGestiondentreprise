package org.example.plateformegestiondentreprise.agentsia.restcontrollers;

import jakarta.validation.Valid;
import org.example.plateformegestiondentreprise.agentsia.agents.StockAgent;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockAgentRequest;
import org.example.plateformegestiondentreprise.agentsia.dtos.StockAgentResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agents/stock")
public class StockAgentController {

    private final StockAgent agent;

    public StockAgentController(StockAgent agent) {
        this.agent = agent;
    }

    @PostMapping("/ask")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public StockAgentResponse ask(@Valid @RequestBody StockAgentRequest request, @AuthenticationPrincipal Jwt jwt) {
        return new StockAgentResponse(agent.ask(request.question(), jwt.getTokenValue()));
    }
}

package org.example.plateformegestiondentreprise.agentsia.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agents")
public class AgentsIaController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "agents-public-ok";
    }
}

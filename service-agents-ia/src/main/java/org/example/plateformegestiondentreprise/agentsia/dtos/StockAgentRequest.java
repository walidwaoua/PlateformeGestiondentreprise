package org.example.plateformegestiondentreprise.agentsia.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StockAgentRequest(@NotBlank @Size(max = 2000) String question) {}

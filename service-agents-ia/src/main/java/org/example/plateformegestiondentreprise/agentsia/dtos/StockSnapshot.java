package org.example.plateformegestiondentreprise.agentsia.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StockSnapshot(List<StockPosition> positions) {}

package org.example.plateformegestiondentreprise.analytics.dtos;

import java.time.Instant;
import java.util.List;

public record DashboardResponse(List<DashboardProduct> products, List<MovementDay> movements,
                                List<OrderSummary> orders, Instant generatedAt) {
}

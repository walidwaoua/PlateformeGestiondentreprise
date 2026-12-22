package org.example.plateformegestiondentreprise.analytics.restcontrollers;

import org.example.plateformegestiondentreprise.analytics.dtos.DashboardResponse;
import org.example.plateformegestiondentreprise.analytics.services.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final DashboardService dashboardService;

    public AnalyticsController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public DashboardResponse dashboard(@RequestParam(defaultValue = "false") boolean refresh) {
        return refresh ? dashboardService.refreshDashboard() : dashboardService.readDashboard();
    }

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "analytics-public-ok";
    }
}

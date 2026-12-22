package org.example.plateformegestiondentreprise.analytics.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "analytics-public-ok";
    }
}

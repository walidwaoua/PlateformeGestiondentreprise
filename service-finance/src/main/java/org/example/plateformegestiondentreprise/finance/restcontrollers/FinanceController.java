package org.example.plateformegestiondentreprise.finance.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "finance-public-ok";
    }
}

package org.example.plateformegestiondentreprise.catalogue.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "catalogue-public-ok";
    }
}

package org.example.plateformegestiondentreprise.fournisseurs.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fournisseurs")
public class FournisseursController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "fournisseurs-public-ok";
    }
}

package org.example.plateformegestiondentreprise.notification.restcontrollers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @GetMapping("/public/ping")
    public String pingPublic() {
        return "notifications-public-ok";
    }
}

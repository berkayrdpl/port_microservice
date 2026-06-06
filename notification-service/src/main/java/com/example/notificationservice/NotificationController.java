package com.example.notificationservice;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notify")
public class NotificationController {

    @PostMapping
    public String notify(@RequestBody NotificationRequest req) {
        return "notification sent to=" + req.to() + " message=" + req.message();
    }

    public record NotificationRequest(@NotBlank String to, @NotBlank String message) {}
}

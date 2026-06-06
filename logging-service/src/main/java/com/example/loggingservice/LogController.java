package com.example.loggingservice;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logs")
public class LogController {

    @PostMapping
    public String log(@RequestBody LogRequest req) {
        return "logged: " + req.level() + " - " + req.message();
    }

    @GetMapping("/status")
    public String status() {
        return "logging-service up";
    }

    public record LogRequest(@NotBlank String level, @NotBlank String message) {}
}

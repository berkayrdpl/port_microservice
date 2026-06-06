package com.example.configservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ConfigController {

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "service", "config-service",
                "hint", "In a real system this would act as a config server or config API."
        );
    }
}

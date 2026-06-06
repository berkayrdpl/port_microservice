package com.example.monitoringservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MonitorController {

    @GetMapping("/status")
    public String status() {
        return "monitoring-service up";
    }
}

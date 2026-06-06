package com.example.reportingservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    @GetMapping("/status")
    public String status() {
        return "reporting-service up";
    }

    @GetMapping("/report")
    public String report() {
        return "sample report: OK";
    }
}

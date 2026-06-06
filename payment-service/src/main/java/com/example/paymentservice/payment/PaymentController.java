package com.example.paymentservice.payment;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) { this.service = service; }

    @GetMapping
    public List<Payment> list() { return service.list(); }

    @PostMapping
    public Payment create(@Valid @RequestBody Payment payment) { return service.create(payment); }
}

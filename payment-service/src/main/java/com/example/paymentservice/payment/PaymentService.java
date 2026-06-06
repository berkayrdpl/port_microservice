package com.example.paymentservice.payment;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) { this.repo = repo; }

    public List<Payment> list() { return repo.findAll(); }
    public Payment create(Payment payment) { return repo.save(payment); }
}

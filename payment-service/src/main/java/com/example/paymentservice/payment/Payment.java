package com.example.paymentservice.payment;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name="payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String reference;

    @Min(0)
    private double amount;

    public Payment() {}

    public Payment(String reference, double amount) {
        this.reference = reference;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public double getAmount() { return amount; }

    public void setId(Long id) { this.id = id; }
    public void setReference(String reference) { this.reference = reference; }
    public void setAmount(double amount) { this.amount = amount; }
}

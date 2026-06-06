package com.example.reservationservice.reservation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name="reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String customer;

    @NotBlank
    private String berthCode;

    /**
     * Demo amaçlı ek alan: rezervasyon yapılan geminin adı.
     */
    @NotBlank
    private String shipName;

    /**
     * Demo amaçlı ek alan: kaç gün yanaşacağı.
     */
    @Positive
    private int days;

    public Reservation() {}

    public Reservation(String customer, String berthCode, String shipName, int days) {
        this.customer = customer;
        this.berthCode = berthCode;
        this.shipName = shipName;
        this.days = days;
    }

    public Long getId() { return id; }
    public String getCustomer() { return customer; }
    public String getBerthCode() { return berthCode; }
    public String getShipName() { return shipName; }
    public int getDays() { return days; }

    public void setId(Long id) { this.id = id; }
    public void setCustomer(String customer) { this.customer = customer; }
    public void setBerthCode(String berthCode) { this.berthCode = berthCode; }
    public void setShipName(String shipName) { this.shipName = shipName; }
    public void setDays(int days) { this.days = days; }
}

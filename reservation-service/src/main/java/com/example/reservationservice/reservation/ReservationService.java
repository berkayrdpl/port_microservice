package com.example.reservationservice.reservation;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository repo;

    public ReservationService(ReservationRepository repo) { this.repo = repo; }

    public List<Reservation> list() { return repo.findAll(); }
    public Reservation create(Reservation r) { return repo.save(r); }

    /**
     * Bu basit projede bir berth'e bir rezervasyon yapılmışsa "dolu" kabul ediyoruz.
     */
    public boolean isAvailable(String berthCode) {
        return berthCode != null && !repo.existsByBerthCode(berthCode);
    }
}

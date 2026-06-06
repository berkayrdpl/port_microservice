package com.example.berthservice.berth;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BerthService {
    private final BerthRepository repo;

    public BerthService(BerthRepository repo) { this.repo = repo; }

    public List<Berth> list() { return repo.findAll(); }
    public Berth create(Berth berth) { return repo.save(berth); }
}

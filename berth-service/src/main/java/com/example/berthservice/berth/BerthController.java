package com.example.berthservice.berth;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/berths")
public class BerthController {

    private final BerthService service;

    public BerthController(BerthService service) { this.service = service; }

    @GetMapping
    public List<Berth> list() { return service.list(); }

    @PostMapping
    public Berth create(@Valid @RequestBody Berth berth) { return service.create(berth); }
}

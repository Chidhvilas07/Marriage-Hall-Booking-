package com.example.marriagehall.controller;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.dto.SummaryDTO;
import com.example.marriagehall.service.MarriageHallService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/v1/hallbookings", "/api/v1/hall-bookings"})
public class MarriageHallController {

    private final MarriageHallService service;

    public MarriageHallController(MarriageHallService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HallBookingDTO> add(@Valid @RequestBody HallBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping
    public List<HallBookingDTO> display() { return service.getAll(); }

    @GetMapping("/{id}")
    public HallBookingDTO getById(@PathVariable Integer id) { return service.getById(id); }

    @PutMapping("/{id}")
    public HallBookingDTO update(@PathVariable Integer id, @Valid @RequestBody HallBookingDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/dates")
    public List<HallBookingDTO> dates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.byDateRange(start, end);
    }

    @GetMapping("/reports/capacity")
    public List<HallBookingDTO> capacity(@RequestParam Integer minCapacity) { return service.byMinCapacity(minCapacity); }

    @GetMapping("/reports/status")
    public List<HallBookingDTO> status(@RequestParam String status) { return service.byStatus(status); }

    @GetMapping("/reports/summary")
    public SummaryDTO summary() { return service.summary(); }
}

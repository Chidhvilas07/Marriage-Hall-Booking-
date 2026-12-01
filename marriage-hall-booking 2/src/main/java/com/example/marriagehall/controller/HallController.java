package com.example.marriagehall.controller;

import com.example.marriagehall.dto.*;
import com.example.marriagehall.service.HallService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/halls")
public class HallController {

    private final HallService service;

    public HallController(HallService service) { this.service = service; }

    /** Browse / search halls. All filters are optional. */
    @GetMapping
    public List<HallDTO> search(@RequestParam(required = false) String city,
                                @RequestParam(required = false) Integer minCapacity,
                                @RequestParam(required = false) BigDecimal maxPrice,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.search(city, minCapacity, maxPrice, keyword, date);
    }

    @GetMapping("/cities")
    public List<String> cities() { return service.cities(); }

    @GetMapping("/{id}")
    public HallDTO get(@PathVariable Integer id) { return service.get(id); }

    @PostMapping
    public ResponseEntity<HallDTO> list(@Valid @RequestBody HallDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public HallDTO update(@PathVariable Integer id, @Valid @RequestBody HallDTO dto) { return service.update(id, dto); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/booked-dates")
    public List<LocalDate> bookedDates(@PathVariable Integer id) { return service.bookedDates(id); }

    @PostMapping("/{id}/book")
    public ResponseEntity<HallBookingDTO> book(@PathVariable Integer id, @Valid @RequestBody BookRequestDTO req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.book(id, req));
    }
}

package com.example.marriagehall.service;

import com.example.marriagehall.dto.BookRequestDTO;
import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.dto.HallDTO;
import com.example.marriagehall.entity.Hall;
import com.example.marriagehall.exception.BookingConflictException;
import com.example.marriagehall.exception.ResourceNotFoundException;
import com.example.marriagehall.repository.HallRepository;
import com.example.marriagehall.repository.MarriageHallRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HallService {

    private final HallRepository halls;
    private final MarriageHallRepository bookings;
    private final MarriageHallService bookingService;

    public HallService(HallRepository halls, MarriageHallRepository bookings, MarriageHallService bookingService) {
        this.halls = halls;
        this.bookings = bookings;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public List<HallDTO> search(String city, Integer minCapacity, BigDecimal maxPrice, String keyword, LocalDate date) {
        Set<String> busy = date == null ? Set.of() : new HashSet<>(bookings.findBookedHallNames(date));
        String kw = blankToNull(keyword) == null ? null : keyword.trim().toLowerCase();
        return halls.findByActiveTrue().stream()
                .filter(h -> blankToNull(city) == null || h.getCity().equalsIgnoreCase(city.trim()))
                .filter(h -> minCapacity == null || h.getCapacity() >= minCapacity)
                .filter(h -> maxPrice == null || h.getPricePerDay().compareTo(maxPrice) <= 0)
                .filter(h -> kw == null || h.getName().toLowerCase().contains(kw)
                        || h.getCity().toLowerCase().contains(kw)
                        || (h.getDescription() != null && h.getDescription().toLowerCase().contains(kw)))
                .filter(h -> !busy.contains(h.getName().toLowerCase()))
                .sorted(Comparator.comparing(Hall::getPricePerDay))
                .map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<String> cities() {
        return halls.findByActiveTrue().stream().map(Hall::getCity).distinct().sorted().toList();
    }

    @Transactional(readOnly = true)
    public HallDTO get(Integer id) { return toDto(find(id)); }

    public HallDTO create(HallDTO dto) {
        if (halls.existsByNameIgnoreCase(dto.getName().trim()))
            throw new BookingConflictException("A hall named '" + dto.getName().trim() + "' already exists");
        Hall h = new Hall();
        copy(dto, h);
        h.setActive(true);
        return toDto(halls.save(h));
    }

    public HallDTO update(Integer id, HallDTO dto) {
        Hall h = find(id);
        if (halls.existsByNameIgnoreCaseAndHallIdNot(dto.getName().trim(), id))
            throw new BookingConflictException("A hall named '" + dto.getName().trim() + "' already exists");
        copy(dto, h);
        return toDto(halls.save(h));
    }

    public void delete(Integer id) { halls.delete(find(id)); }

    @Transactional(readOnly = true)
    public List<LocalDate> bookedDates(Integer id) {
        return bookings.findBookedDates(find(id).getName(), LocalDate.now());
    }

    /** Instant booking of a listed hall: creates a CONFIRMED booking at the hall's price. */
    public HallBookingDTO book(Integer id, BookRequestDTO req) {
        Hall h = find(id);
        if (!h.isActive()) throw new IllegalArgumentException("This hall is not available for booking");
        if (req.getGuests() > h.getCapacity())
            throw new IllegalArgumentException("This hall seats up to " + h.getCapacity() + " guests");
        HallBookingDTO b = new HallBookingDTO();
        b.setCustomerName(req.getCustomerName());
        b.setCustomerPhone(req.getCustomerPhone());
        b.setHallName(h.getName());
        b.setHallId(h.getHallId());
        b.setEventDate(req.getEventDate());
        b.setHallCapacity(h.getCapacity());
        b.setRentAmount(h.getPricePerDay());
        b.setBookingStatus("CONFIRMED");
        return bookingService.create(b);   // runs the double-booking check
    }

    private Hall find(Integer id) {
        return halls.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hall not found with id " + id));
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s; }

    private void copy(HallDTO d, Hall h) {
        h.setName(d.getName().trim());
        h.setCity(d.getCity().trim());
        h.setAddress(d.getAddress().trim());
        h.setDescription(blankToNull(d.getDescription()));
        h.setCapacity(d.getCapacity());
        h.setPricePerDay(d.getPricePerDay());
        h.setAmenities(blankToNull(d.getAmenities()));
        h.setImageUrl(blankToNull(d.getImageUrl()));
        h.setOwnerName(d.getOwnerName().trim());
        h.setOwnerPhone(d.getOwnerPhone().trim());
    }

    private HallDTO toDto(Hall h) {
        HallDTO d = new HallDTO();
        d.setHallId(h.getHallId());
        d.setName(h.getName());
        d.setCity(h.getCity());
        d.setAddress(h.getAddress());
        d.setDescription(h.getDescription());
        d.setCapacity(h.getCapacity());
        d.setPricePerDay(h.getPricePerDay());
        d.setAmenities(h.getAmenities());
        d.setImageUrl(h.getImageUrl());
        d.setOwnerName(h.getOwnerName());
        d.setOwnerPhone(h.getOwnerPhone());
        return d;
    }
}

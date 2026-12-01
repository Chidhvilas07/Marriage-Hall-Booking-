package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.dto.SummaryDTO;
import com.example.marriagehall.entity.MarriageHallBooking;
import com.example.marriagehall.exception.BookingConflictException;
import com.example.marriagehall.exception.ResourceNotFoundException;
import com.example.marriagehall.repository.MarriageHallRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MarriageHallServiceImpl implements MarriageHallService {

    private final MarriageHallRepository repository;

    public MarriageHallServiceImpl(MarriageHallRepository repository) {
        this.repository = repository;
    }

    @Override
    public HallBookingDTO create(HallBookingDTO dto) {
        checkConflict(dto, null);
        MarriageHallBooking entity = new MarriageHallBooking();
        copy(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> getAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public HallBookingDTO getById(Integer id) {
        return toDto(find(id));
    }

    @Override
    public HallBookingDTO update(Integer id, HallBookingDTO dto) {
        MarriageHallBooking entity = find(id);
        checkConflict(dto, id);
        copy(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    public void delete(Integer id) {
        repository.delete(find(id));
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> byDateRange(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("Start date must not be after end date");
        return repository.findByEventDateBetween(start, end).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> byMinCapacity(Integer minCapacity) {
        if (minCapacity == null || minCapacity < 0) throw new IllegalArgumentException("minCapacity must be zero or more");
        return repository.findByHallCapacityGreaterThanEqual(minCapacity).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<HallBookingDTO> byStatus(String status) {
        if (status == null || !status.matches("(?i)CONFIRMED|PENDING|CANCELLED"))
            throw new IllegalArgumentException("Status must be CONFIRMED, PENDING or CANCELLED");
        return repository.findByBookingStatusIgnoreCase(status).stream().map(this::toDto).toList();
    }

    @Override @Transactional(readOnly = true)
    public SummaryDTO summary() {
        BigDecimal revenue = repository.findByBookingStatusIgnoreCase("CONFIRMED").stream()
                .map(MarriageHallBooking::getRentAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SummaryDTO(repository.count(),
                repository.countByBookingStatusIgnoreCase("CONFIRMED"),
                repository.countByBookingStatusIgnoreCase("PENDING"),
                repository.countByBookingStatusIgnoreCase("CANCELLED"), revenue);
    }

    private MarriageHallBooking find(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
    }

    private void checkConflict(HallBookingDTO dto, Integer excludeId) {
        if ("CANCELLED".equalsIgnoreCase(dto.getBookingStatus())) return;
        if (repository.existsConflict(dto.getHallName().trim(), dto.getEventDate(), excludeId))
            throw new BookingConflictException("Hall '" + dto.getHallName().trim() + "' is already booked on " + dto.getEventDate());
    }

    private void copy(HallBookingDTO d, MarriageHallBooking e) {
        e.setCustomerName(d.getCustomerName().trim());
        e.setHallName(d.getHallName().trim());
        e.setEventDate(d.getEventDate());
        e.setHallCapacity(d.getHallCapacity());
        e.setRentAmount(d.getRentAmount());
        e.setBookingStatus(d.getBookingStatus().toUpperCase());
        e.setHallId(d.getHallId());
        e.setCustomerPhone(d.getCustomerPhone());
    }

    private HallBookingDTO toDto(MarriageHallBooking e) {
        HallBookingDTO d = new HallBookingDTO();
        d.setBookingId(e.getBookingId());
        d.setCustomerName(e.getCustomerName());
        d.setHallName(e.getHallName());
        d.setEventDate(e.getEventDate());
        d.setHallCapacity(e.getHallCapacity());
        d.setRentAmount(e.getRentAmount());
        d.setBookingStatus(e.getBookingStatus());
        d.setHallId(e.getHallId());
        d.setCustomerPhone(e.getCustomerPhone());
        return d;
    }
}

package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.dto.SummaryDTO;
import java.time.LocalDate;
import java.util.List;

public interface MarriageHallService {
    HallBookingDTO create(HallBookingDTO dto);
    List<HallBookingDTO> getAll();
    HallBookingDTO getById(Integer id);
    HallBookingDTO update(Integer id, HallBookingDTO dto);
    void delete(Integer id);
    List<HallBookingDTO> byDateRange(LocalDate start, LocalDate end);
    List<HallBookingDTO> byMinCapacity(Integer minCapacity);
    List<HallBookingDTO> byStatus(String status);
    SummaryDTO summary();
}

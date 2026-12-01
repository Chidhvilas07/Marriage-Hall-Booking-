package com.example.marriagehall.repository;

import com.example.marriagehall.entity.MarriageHallBooking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MarriageHallRepository extends JpaRepository<MarriageHallBooking, Integer> {

    List<MarriageHallBooking> findByEventDateBetween(LocalDate start, LocalDate end);

    List<MarriageHallBooking> findByHallCapacityGreaterThanEqual(Integer capacity);

    List<MarriageHallBooking> findByBookingStatusIgnoreCase(String status);

    @Query("SELECT b.eventDate FROM MarriageHallBooking b WHERE LOWER(b.hallName) = LOWER(:hall) "
         + "AND b.eventDate >= :from AND UPPER(b.bookingStatus) <> 'CANCELLED' ORDER BY b.eventDate")
    List<LocalDate> findBookedDates(@Param("hall") String hall, @Param("from") LocalDate from);

    @Query("SELECT LOWER(b.hallName) FROM MarriageHallBooking b WHERE b.eventDate = :date "
         + "AND UPPER(b.bookingStatus) <> 'CANCELLED'")
    List<String> findBookedHallNames(@Param("date") LocalDate date);

    long countByBookingStatusIgnoreCase(String status);

    /** Active (non-cancelled) bookings for the same hall and date, optionally ignoring one booking (used on update). */
    @Query("""
           SELECT COUNT(b) > 0 FROM MarriageHallBooking b
           WHERE LOWER(b.hallName) = LOWER(:hall) AND b.eventDate = :date
             AND UPPER(b.bookingStatus) <> 'CANCELLED'
             AND (:excludeId IS NULL OR b.bookingId <> :excludeId)
           """)
    boolean existsConflict(@Param("hall") String hall, @Param("date") LocalDate date, @Param("excludeId") Integer excludeId);
}

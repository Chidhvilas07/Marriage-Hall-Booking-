package com.aurelia.hallbooking.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "MarriageHallBookings")
public class MarriageHallBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingID")
    private Integer bookingId;

    @Column(name = "booking_ref", nullable = false, unique = true, length = 32)
    private String bookingRef;

    @NotBlank(message = "Customer name is required.")
    @Size(min = 2, max = 100, message = "Customer name must be between 2 and 100 characters.")
    @Column(name = "CustomerName", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_phone", nullable = false, length = 20)
    private String customerPhone;

    @Email(message = "Enter a valid email address.")
    @Column(name = "customer_email", nullable = false, length = 120)
    private String customerEmail;

    @NotBlank(message = "Hall name is required.")
    @Size(min = 2, max = 100, message = "Hall name must be between 2 and 100 characters.")
    @Column(name = "HallName", nullable = false, length = 100)
    private String hallName;

    @Column(name = "event_type", nullable = false, length = 40)
    private String eventType = "Wedding";

    @NotNull(message = "Event date is required.")
    @Column(name = "EventDate", nullable = false)
    private LocalDate eventDate;

    @Column(name = "time_slot", nullable = false, length = 20)
    private String timeSlot = "FULL_DAY";

    @NotNull(message = "Hall capacity is required.")
    @Min(value = 51, message = "Hall capacity must be greater than 50.")
    @Max(value = 5000, message = "Hall capacity cannot exceed 5000.")
    @Column(name = "HallCapacity", nullable = false)
    private Integer hallCapacity;

    @Min(value = 20, message = "Expected guests must be at least 20.")
    @Column(name = "expected_guests", nullable = false)
    private Integer expectedGuests;

    @NotNull(message = "Rent amount is required.")
    @DecimalMin(value = "0.01", message = "Rent amount must be greater than 0.")
    @Column(name = "RentAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal rentAmount;

    @Column(name = "catering_package", nullable = false, length = 30)
    private String cateringPackage = "NONE";

    @Column(name = "decor_tier", nullable = false, length = 30)
    private String decorTier = "CLASSIC";

    @Column(name = "catering_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal cateringCost = BigDecimal.ZERO;

    @Column(name = "decor_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal decorCost = BigDecimal.ZERO;

    @Column(name = "gst_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Advance paid must be 0 or greater.")
    @Column(name = "advance_paid", nullable = false, precision = 10, scale = 2)
    private BigDecimal advancePaid = BigDecimal.ZERO;

    @Column(name = "balance_due", nullable = false, precision = 10, scale = 2)
    private BigDecimal balanceDue = BigDecimal.ZERO;

    @NotBlank(message = "Booking status is required.")
    @Pattern(regexp = "CONFIRMED|PENDING|CANCELLED", message = "Booking status must be CONFIRMED, PENDING, or CANCELLED.")
    @Column(name = "BookingStatus", nullable = false, length = 20)
    private String bookingStatus = "CONFIRMED";

    @Size(max = 500)
    @Column(name = "special_requests", length = 500)
    private String specialRequests = "";

    @Column(name = "created_at", nullable = false, length = 40)
    private String createdAt;

    @Column(name = "updated_at", nullable = false, length = 40)
    private String updatedAt;

    public Integer getBookingId() { return bookingId; }
    public void setBookingId(Integer bookingId) { this.bookingId = bookingId; }

    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getHallName() { return hallName; }
    public void setHallName(String hallName) { this.hallName = hallName; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public Integer getHallCapacity() { return hallCapacity; }
    public void setHallCapacity(Integer hallCapacity) { this.hallCapacity = hallCapacity; }

    public Integer getExpectedGuests() { return expectedGuests; }
    public void setExpectedGuests(Integer expectedGuests) { this.expectedGuests = expectedGuests; }

    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }

    public String getCateringPackage() { return cateringPackage; }
    public void setCateringPackage(String cateringPackage) { this.cateringPackage = cateringPackage; }

    public String getDecorTier() { return decorTier; }
    public void setDecorTier(String decorTier) { this.decorTier = decorTier; }

    public BigDecimal getCateringCost() { return cateringCost; }
    public void setCateringCost(BigDecimal cateringCost) { this.cateringCost = cateringCost; }

    public BigDecimal getDecorCost() { return decorCost; }
    public void setDecorCost(BigDecimal decorCost) { this.decorCost = decorCost; }

    public BigDecimal getGstAmount() { return gstAmount; }
    public void setGstAmount(BigDecimal gstAmount) { this.gstAmount = gstAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getAdvancePaid() { return advancePaid; }
    public void setAdvancePaid(BigDecimal advancePaid) { this.advancePaid = advancePaid; }

    public BigDecimal getBalanceDue() { return balanceDue; }
    public void setBalanceDue(BigDecimal balanceDue) { this.balanceDue = balanceDue; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}

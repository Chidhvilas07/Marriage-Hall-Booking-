package com.example.marriagehall.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class BookRequestDTO {
    @NotBlank(message = "Your name is required") @Size(max = 100)
    private String customerName;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "Enter a valid phone number")
    private String customerPhone;

    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be a future date")
    private LocalDate eventDate;

    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "Guests must be at least 1")
    private Integer guests;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public Integer getGuests() { return guests; }
    public void setGuests(Integer guests) { this.guests = guests; }
}

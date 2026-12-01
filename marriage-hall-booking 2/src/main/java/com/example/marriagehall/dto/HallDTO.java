package com.example.marriagehall.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class HallDTO {
    private Integer hallId;

    @NotBlank(message = "Hall name is required") @Size(max = 100)
    private String name;

    @NotBlank(message = "City is required") @Size(max = 60)
    private String city;

    @NotBlank(message = "Address is required") @Size(max = 200)
    private String address;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotNull(message = "Capacity is required")
    @Min(value = 51, message = "Capacity must be greater than 50")
    private Integer capacity;

    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price allows up to 8 digits and 2 decimals")
    private BigDecimal pricePerDay;

    @Size(max = 300, message = "Amenities must be at most 300 characters")
    private String amenities;

    @Size(max = 500, message = "Image URL is too long")
    private String imageUrl;

    @NotBlank(message = "Host name is required") @Size(max = 100)
    private String ownerName;

    @NotBlank(message = "Host phone is required")
    @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "Enter a valid phone number")
    private String ownerPhone;

    public Integer getHallId() { return hallId; }
    public void setHallId(Integer hallId) { this.hallId = hallId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public BigDecimal getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(BigDecimal pricePerDay) { this.pricePerDay = pricePerDay; }
    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
}

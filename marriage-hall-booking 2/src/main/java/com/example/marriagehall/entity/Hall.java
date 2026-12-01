package com.example.marriagehall.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Halls")
public class Hall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HallID")
    private Integer hallId;

    @Column(name = "HallName", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "City", nullable = false, length = 60)
    private String city;

    @Column(name = "Address", nullable = false, length = 200)
    private String address;

    @Column(name = "Description", length = 1000)
    private String description;

    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Column(name = "PricePerDay", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @Column(name = "Amenities", length = 300)
    private String amenities;

    @Column(name = "ImageUrl", length = 500)
    private String imageUrl;

    @Column(name = "OwnerName", nullable = false, length = 100)
    private String ownerName;

    @Column(name = "OwnerPhone", nullable = false, length = 20)
    private String ownerPhone;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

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
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

package com.aurelia.hallbooking.config;

import com.aurelia.hallbooking.dto.HallBookingDTO;
import com.aurelia.hallbooking.entity.Hall;
import com.aurelia.hallbooking.repository.HallRepository;
import com.aurelia.hallbooking.repository.MarriageHallRepository;
import com.aurelia.hallbooking.service.MarriageHallService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final HallRepository hallRepository;
    private final MarriageHallRepository bookingRepository;
    private final MarriageHallService marriageHallService;

    public DataInitializer(
            HallRepository hallRepository,
            MarriageHallRepository bookingRepository,
            MarriageHallService marriageHallService) {
        this.hallRepository = hallRepository;
        this.bookingRepository = bookingRepository;
        this.marriageHallService = marriageHallService;
    }

    @Override
    public void run(String... args) {
        if (hallRepository.count() == 0) {
            hallRepository.saveAll(List.of(
                    buildHall(
                            "Royal Darbar Grand Ballroom", "royal-darbar", "Heritage Ballroom",
                            850, new BigDecimal("285000.00"), "East Heritage Wing", 220, 4, true,
                            "/images/hall_royal_darbar_1796103473274.jpg",
                            "Pillarless sandstone ballroom with soaring 32-foot chandelier vaults, acoustic concert rigging, and dedicated pre-function foyer.",
                            "[\"Central Chilled Air Conditioning\",\"4 Private Bridal Suites\",\"220 Valet Parking Bays\",\"Dedicated Catering Prep Kitchen\",\"Dual Backup Generators\"]"
                    ),
                    buildHall(
                            "Emerald Courtyard Lawn", "emerald-courtyard", "Garden Courtyard",
                            600, new BigDecimal("215000.00"), "South Colonnade Gardens", 160, 2, false,
                            "/images/hall_emerald_courtyard_1796103474064.jpg",
                            "Manicured open-air wedding lawn framed by travertine colonnades, engineered weather-ready canopy anchors, and twilight garden lighting.",
                            "[\"Open-Air Colonnade Pavilion\",\"Rain-Ready Canopy Anchors\",\"2 Changing Pavilions\",\"160 Valet Parking Bays\",\"Outdoor Sound Permit Ready\"]"
                    ),
                    buildHall(
                            "Pearl Glass Conservatory", "pearl-conservatory", "Glass Conservatory",
                            320, new BigDecimal("165000.00"), "Botanical Atrium Wing", 110, 2, true,
                            "/images/hall_pearl_conservatory_1796103474398.jpg",
                            "Sunlit bronze-and-glass botanical hall surrounded by mature olive trees, ideal for daytime muhurthams, engagements, and intimate receptions.",
                            "[\"Climate-Controlled Glass Atrium\",\"Natural Daylight Architecture\",\"2 Executive Green Rooms\",\"Acoustic Glass Insulation\",\"Direct Garden Terrace Access\"]"
                    ),
                    buildHall(
                            "Saffron Sky Terrace", "saffron-terrace", "Rooftop Terrace",
                            180, new BigDecimal("115000.00"), "Penthouse Level 09", 85, 1, false,
                            "/images/hall_saffron_terrace_1796103475311.jpg",
                            "Elevated travertine rooftop deck overlooking the city horizon, built for sangeet evenings, cocktail receptions, and sunset vows.",
                            "[\"Panoramic Horizon Deck\",\"Architectural Pergola Lighting\",\"1 VIP Lounge Suite\",\"Dedicated Cocktail Service Bar\",\"Private Express Elevator\"]"
                    )
            ));
        }

        if (bookingRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            List<HallBookingDTO> seeds = List.of(
                    buildSeed("Aarav & Meera Deshmukh", "+91 98450 22190", "aarav.deshmukh@example.com",
                            "Royal Darbar Grand Ballroom", "Wedding", today.plusDays(14), "FULL_DAY",
                            800, 720, "285000", "GRAND_FEAST", "HERITAGE_MANDAP", "750000", "CONFIRMED",
                            "Traditional South Indian brass lamp entrance & separate Jain dining counter."),
                    buildSeed("Kavya & Siddharth Rao", "+91 99012 44812", "kavya.rao@example.com",
                            "Emerald Courtyard Lawn", "Reception", today.plusDays(21), "EVENING",
                            550, 480, "215000", "ROYAL_VEG", "BESPOKE_ROYAL", "420000", "CONFIRMED",
                            "Live acoustic sitar quartet setup near colonnade arches."),
                    buildSeed("Rohan & Ananya Kulkarni", "+91 97411 88320", "rohan.k@example.com",
                            "Pearl Glass Conservatory", "Engagement", today.plusDays(26), "MORNING",
                            280, 240, "165000", "ROYAL_VEG", "CLASSIC", "150000", "PENDING",
                            "Ivory floral aisle runner and morning filter coffee bar."),
                    buildSeed("Nikhil & Shreya Shetty", "+91 98804 71209", "shreya.shetty@example.com",
                            "Saffron Sky Terrace", "Sangeet", today.plusDays(33), "EVENING",
                            160, 145, "115000", "BESPOKE_BANQUET", "HERITAGE_MANDAP", "250000", "CONFIRMED",
                            "LED-free warm lantern perimeter & raised wooden dance stage."),
                    buildSeed("Vikramaditya & Tara Nair", "+91 96115 30944", "vikram.nair@example.com",
                            "Royal Darbar Grand Ballroom", "Reception", today.plusDays(45), "FULL_DAY",
                            850, 810, "285000", "BESPOKE_BANQUET", "BESPOKE_ROYAL", "1000000", "CONFIRMED",
                            "Full VIP valet escort and silver-service head table."),
                    buildSeed("Pranav & Diya Menon", "+91 94480 65123", "diya.menon@example.com",
                            "Emerald Courtyard Lawn", "Wedding", today.plusDays(52), "FULL_DAY",
                            500, 420, "215000", "NONE", "CLASSIC", "0", "CANCELLED",
                            "Date rescheduled by family."),
                    buildSeed("Arjun & Sneha Hegde", "+91 99860 11904", "arjun.hegde@example.com",
                            "Pearl Glass Conservatory", "Anniversary", today.plusDays(18), "EVENING",
                            220, 180, "165000", "GRAND_FEAST", "CLASSIC", "200000", "PENDING",
                            "25th anniversary family photo gallery easement in foyer.")
            );
            seeds.forEach(marriageHallService::createBooking);
        }
    }

    private Hall buildHall(String name, String slug, String category, int maxCap, BigDecimal baseRent,
                           String location, int parking, int suites, boolean ac, String img,
                           String desc, String amenitiesJson) {
        Hall h = new Hall();
        h.setName(name);
        h.setSlug(slug);
        h.setCategory(category);
        h.setMaxCapacity(maxCap);
        h.setBaseRent(baseRent);
        h.setLocation(location);
        h.setParkingSpaces(parking);
        h.setBridalSuites(suites);
        h.setAirConditioned(ac);
        h.setImageUrl(img);
        h.setDescription(desc);
        h.setAmenitiesJson(amenitiesJson);
        return h;
    }

    private HallBookingDTO buildSeed(String customer, String phone, String email, String hall,
                                     String eventType, LocalDate date, String slot, int cap, int guests,
                                     String rent, String catering, String decor, String advance,
                                     String status, String requests) {
        HallBookingDTO dto = new HallBookingDTO();
        dto.setCustomerName(customer);
        dto.setCustomerPhone(phone);
        dto.setCustomerEmail(email);
        dto.setHallName(hall);
        dto.setEventType(eventType);
        dto.setEventDate(date);
        dto.setTimeSlot(slot);
        dto.setHallCapacity(cap);
        dto.setExpectedGuests(guests);
        dto.setRentAmount(new BigDecimal(rent));
        dto.setCateringPackage(catering);
        dto.setDecorTier(decor);
        dto.setAdvancePaid(new BigDecimal(advance));
        dto.setBookingStatus(status);
        dto.setSpecialRequests(requests);
        return dto;
    }
}

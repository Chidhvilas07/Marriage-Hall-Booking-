package com.example.marriagehall;

import com.example.marriagehall.entity.Hall;
import com.example.marriagehall.repository.HallRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds a few sample halls on first start so the marketplace is not empty. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final HallRepository repo;

    public DataSeeder(HallRepository repo) { this.repo = repo; }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        add("Grand Orchid", "Bengaluru", "12 MG Road", 400, "150000", "AC,Parking,Catering,Stage,Bridal Suite",
            "A grand air-conditioned banquet hall in the heart of the city with a large stage and a dedicated bridal suite.", "Anita Rao", "9800000001");
        add("Royal Palace", "Bengaluru", "45 Whitefield Main Rd", 800, "260000", "AC,Parking,Catering,Stage,Decor,Valet",
            "Palace-style hall for big celebrations, with a lawn for evening receptions and valet parking.", "Ravi Kumar", "9800000002");
        add("Jasmine Hall", "Mysuru", "8 Palace Road", 250, "85000", "AC,Parking,Catering",
            "Warm, traditional hall close to the palace. Ideal for mid-sized weddings and engagements.", "Meena Iyer", "9800000003");
        add("Lotus Banquet", "Hyderabad", "22 Banjara Hills", 300, "120000", "AC,Parking,Stage,Decor",
            "Modern banquet with elegant lighting and a pillar-free floor, great for receptions.", "Suresh Reddy", "9800000004");
        add("Sea Breeze Gardens", "Chennai", "5 ECR Beach Road", 500, "180000", "Open Lawn,Parking,Catering,Stage",
            "Seaside garden venue for open-air weddings with a covered stage for rain.", "Priya Nair", "9800000005");
        add("Heritage Mandap", "Mysuru", "17 Chamundi Hill Rd", 150, "60000", "Parking,Catering,Decor",
            "Intimate heritage hall for small and traditional ceremonies.", "Gopal Hegde", "9800000006");
    }

    private void add(String name, String city, String address, int cap, String price, String amenities,
                     String desc, String owner, String phone) {
        Hall h = new Hall();
        h.setName(name); h.setCity(city); h.setAddress(address); h.setCapacity(cap);
        h.setPricePerDay(new BigDecimal(price)); h.setAmenities(amenities); h.setDescription(desc);
        h.setOwnerName(owner); h.setOwnerPhone(phone); h.setActive(true);
        repo.save(h);
    }
}

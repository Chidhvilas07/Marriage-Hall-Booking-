package com.example.marriagehall.repository;

import com.example.marriagehall.entity.Hall;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HallRepository extends JpaRepository<Hall, Integer> {
    List<Hall> findByActiveTrue();
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndHallIdNot(String name, Integer hallId);
}

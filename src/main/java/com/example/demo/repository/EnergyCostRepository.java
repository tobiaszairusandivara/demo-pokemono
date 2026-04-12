package com.example.demo.repository;

import com.example.demo.entity.energy.EnergyCost;
import org.springframework.data.jpa.repository.JpaRepository;

//CHECK
public interface EnergyCostRepository extends JpaRepository<EnergyCost, Long> {
}

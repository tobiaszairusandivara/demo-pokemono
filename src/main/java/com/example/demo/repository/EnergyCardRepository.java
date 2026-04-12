package com.example.demo.repository;

import com.example.demo.entity.energy.EnergyCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnergyCardRepository extends JpaRepository<EnergyCard, Long> {
}

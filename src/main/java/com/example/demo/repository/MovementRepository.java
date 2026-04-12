package com.example.demo.repository;

import com.example.demo.entity.pokemon.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

//CHECK
public interface MovementRepository extends JpaRepository<Movement, Long> {
}

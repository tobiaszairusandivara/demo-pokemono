package com.example.demo.repository;

import com.example.demo.entity.trainer.TrainerCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainerCardRepository extends JpaRepository<TrainerCard, Long> {
}

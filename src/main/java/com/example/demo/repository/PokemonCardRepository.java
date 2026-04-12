package com.example.demo.repository;

import com.example.demo.entity.pokemon.PokemonCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PokemonCardRepository extends JpaRepository<PokemonCard, Long> {
}

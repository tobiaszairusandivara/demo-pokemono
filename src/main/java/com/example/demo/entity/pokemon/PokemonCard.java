package com.example.demo.entity.pokemon;

import com.example.demo.entity.Card;
import com.example.demo.enums.ElementType;
import com.example.demo.enums.EvolutionState;
import com.example.demo.enums.PokemonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "pokemon_cards")
public class PokemonCard extends Card {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PokemonType pokemonType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ElementType pokemonCardElement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvolutionState evolutionState;

    @ManyToOne
    @JoinColumn(name = "evolves_from_id", nullable = false)
    private PokemonCard evolvesFrom;

    @OneToMany(mappedBy = "evolvesFrom")
    private List<PokemonCard> evolvesTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private List<ElementType> weakness;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private List<ElementType> resistance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ElementType escapeCost;

    @Column(nullable = false)
    private Integer lifePoints;

    @OneToMany(mappedBy = "pokemonCard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Movement> movements;
}

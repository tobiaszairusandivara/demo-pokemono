package com.example.demo.entity;

import com.example.demo.entity.energy.EnergyCard;
import com.example.demo.entity.pokemon.PokemonCard;
import com.example.demo.entity.trainer.TrainerCard;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Deck {
    private List<EnergyCard> energyCards;
    private List<TrainerCard> trainerCards;
    private List<PokemonCard> pokemonCards;

    public int getTotal() {
        return energyCards.size() + trainerCards.size() + pokemonCards.size();
    }
}

package com.example.demo.entity.energy;

import com.example.demo.entity.Card;
import com.example.demo.enums.ElementType;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "energy_card")
public class EnergyCard extends Card {
    private ElementType type;
}

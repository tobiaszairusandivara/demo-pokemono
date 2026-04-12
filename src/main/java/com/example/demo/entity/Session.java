package com.example.demo.entity;

import com.example.demo.enums.SessionState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "sessions")
public class Session {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private List<Player> players;

    @Enumerated(EnumType.STRING)
    private SessionState status;
    private String result;
    private Integer turnsPlayed;
}

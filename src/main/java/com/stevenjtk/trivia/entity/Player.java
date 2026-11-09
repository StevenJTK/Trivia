package com.stevenjtk.trivia.entity;

import jakarta.persistence.*;


@Entity
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int wins;

    @Column(unique = true, nullable = false)
    private Long discordId;

    protected Player() {
    }

    public Player(String name, int wins, long discordId) {
        this.name = name;
        this.wins = wins;
        this.discordId = discordId;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }
}

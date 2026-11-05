package com.stevenjtk.trivia.entity;

import jakarta.persistence.*;


@Entity
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long discordId;

    private String name;
    private int wins;

    protected Player() {
    }

    public Player(long discordId) {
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

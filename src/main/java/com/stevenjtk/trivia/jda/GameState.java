package com.stevenjtk.trivia.jda;

import com.stevenjtk.trivia.dto.TriviaQuestion;

import java.util.List;


public class GameState {

    private final long playerId;
    private final List<TriviaQuestion> questions;
    private int currentIndex = 0;
    private int attempts = 0;
    private static final int MAX_ATTEMPTS = 2;

    public GameState(long playerId, List<TriviaQuestion> questions) {
        this.playerId = playerId;
        this.questions = questions;
    }

    public TriviaQuestion getQuestions() {
        return questions.get(currentIndex);
    }

    public int attempts() {
        return attempts++;
    }

    public int getAttempts() {
        return attempts();
    }

    public boolean maxAttempts() {
        return attempts >= MAX_ATTEMPTS;
    }
}

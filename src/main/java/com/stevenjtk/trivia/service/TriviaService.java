package com.stevenjtk.trivia.service;

import com.stevenjtk.trivia.dto.TriviaQuestion;

import com.stevenjtk.trivia.dto.TriviaStart;
import com.stevenjtk.trivia.entity.Player;
import com.stevenjtk.trivia.jda.GameState;

import com.stevenjtk.trivia.repository.UserRepository;
import jakarta.transaction.Transactional;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class TriviaService {

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://the-trivia-api.com/v2/questions"; // Refactor and move it to dedicated package
    private final Map<Long, GameState> activeGames = new ConcurrentHashMap<>();
    private final Map<Long, TriviaStart> activePlayer = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(TriviaService.class);

     /* Things to add:
    Multiple players at once causes a lot of clutter and confusion - see if you can create a seperate GUI for each player
     */

    @Autowired
    public TriviaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Autowired
    UserRepository userRepository;

    public boolean hasActiveGame(long userId) {
        return activeGames.containsKey(userId);
    }

    private Long getEventUserId(IReplyCallback event) {
        return event.getUser().getIdLong();
    }

    public List<TriviaQuestion> getQuestions() {
        TriviaQuestion[] questions = restTemplate.getForObject(API_URL, TriviaQuestion[].class);
        logger.info("Fetching questions from API");
        return questions != null ? Arrays.asList(questions) : List.of();
    }

    public List<String> shuffleAnswers(TriviaQuestion question, long userId) {
        List<String> answers = new ArrayList<>();

        answers.add(question.getCorrectAnswer());
        if (question.getIncorrectAnswers() != null) {
            answers.addAll(question.getIncorrectAnswers());
        }
        logger.debug("Question '{}' shuffled for user {}", question.getQuestion().getText(), userId);
        Collections.shuffle(answers);
        return answers;
    }

    @Transactional
    public void incrementWin(long discordId, int wins) {
        Player player = userRepository.findByDiscordId(discordId).orElseGet(() ->
                userRepository.save(new Player(discordId)));
        player.setWins(player.getWins() + wins);
        userRepository.save(player);
    }

    /***************************************GAMEPLAY LOGIC*********************************************************/

    public void onRequest(long userId, IReplyCallback event) {
        TriviaStart result = onGameStart(userId, event.getChannelIdLong());

        activePlayer.put(getEventUserId(event), result);
        activeGames.put(getEventUserId(event), new GameState(getEventUserId(event), result.getQuestions()));

        TriviaQuestion question = result.getQuestions().get(0);
        List<String> options = result.getOptions().get(question);

        StringBuilder message = new StringBuilder();
        message.append("Question: ").append(question.getQuestion().getText()).append("\n");
        message.append("Options:\n");
        for (int i = 0; i < options.size(); i++) {
            message.append(i + 1).append(". ").append(options.get(i)).append("\n");
        }
        event.getHook().sendMessage(message.toString()).queue();
    }

    public TriviaStart onGameStart(long userId, long channelId) {
        if (activeGames.containsKey(userId)) {
            logger.info("User {} tried to answer a question while already having an active game session", userId);
            return TriviaStart.error("You already have a game session. Type answer if you want to give up");
        }

        List<TriviaQuestion> questions = getQuestions();
        logger.info("Fetched questions for user {}", userId);

        if (questions.isEmpty()) {
            return TriviaStart.error("Question was not found");
        }

        Map<TriviaQuestion, List<String>> optionsMap = new HashMap<>();

        for (TriviaQuestion q : questions) {
            logger.info("Fetched and randomized question output");
            optionsMap.put(q, shuffleAnswers(q, userId));

        }

        GameState newState = new GameState(userId, questions);
        activeGames.put(userId, newState);

        logger.info("New gamestate created for user {}", userId);
        return TriviaStart.success(questions, optionsMap);
    }

    public String onActiveGame(long userId, String input) {
        GameState state = activeGames.get(userId);
        if (state == null) return null;

        String correctAnswer = state.getQuestions().getCorrectAnswer();
        String attempt = input.trim().toLowerCase().replaceAll("[^a-zA-Z0-9 ]", " ");

        if (attempt.equals(correctAnswer.trim().toLowerCase().replaceAll("[^a-zA-Z0-9 ]", " "))) {
            endGame(userId);
            incrementWin(userId, 1);
            return "Correct!";
        }

        state.attempts();
        // ignores 2nd attempt regardless if user gets it correct
        if (state.maxAttempts()) {
            endGame(userId);
            return "You've ran out of attempts! The answer was: " + correctAnswer;
        }

        return "Incorrect! Try again, you have " + state.getAttempts() + " attempt remaining.";

    }

    public void endGame(long userId) {
        logger.info("User {} has ended the game", userId);
        activeGames.remove(userId);
    }
}

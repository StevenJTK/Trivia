package com.stevenjtk.trivia.commands;

import com.stevenjtk.trivia.service.TriviaService;
import net.dv8tion.jda.api.interactions.callbacks.IReplyCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

@Component
public class GameStart extends ListenerAdapter {

    @Autowired
    TriviaService triviaService;

    public void onGameStart(IReplyCallback event, long userId) {
        if (event.getUser().isBot()) return;
        {
            event.deferReply().queue();
            triviaService.onRequest(userId, event);
        }
    }

    public void onResponse(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        long userId = event.getAuthor().getIdLong();

        String reply = triviaService.onActiveGame(userId, event.getMessage().getContentRaw());
        if (reply == null) return;

        event.getChannel().sendMessage(event.getAuthor().getAsMention() + " " + reply).queue();
    }
}

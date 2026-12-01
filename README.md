# Discord Trivia Bot

This project was my thesis project for Stockholm's Technical Institute. This bot was created with the intention of providing my friends and I, a daily trivia challenge as many of us enjoy doing daily Worlde. The bot can be executed on the media platform called Discord.

## Technology
Built entirely in Java 21 within the Spring Boot framework. PostgreSQL is used in order to keep track of user wins. I use [The Trivia API](https://the-trivia-api.com) to fetch the questions and the [Java Discord API](https://jda.wiki/introduction/jda/) in order to display gameplay.

## Local Development

 1. In order to run this bot, you are required to set up a Discord Bot via the Discord Developer Portal. You will then have to call your bot to a server in which you have admin privileges. 
 
 2. Once fully setup, you can clone this repository, provide your bot token into a local .env file and run the program. 
 
 3. Initiate a game by typing /play. Note that the bot expects literal answers, if an answer is "I am Groot", you're required to include the quotes!

 ## How it works

 Once /play has initiated, the program will request five questions from TriviaAPI, shuffles them and displays it to the player and waits for a response. 
 When the player responds, the program can react in one of three ways, it will either provide a correct statement if the user was indeed correct. 
 If the user provided an incorrect answer, the program replies appropriately and informs the user that they have one more attempt.
 If the user is correct after the warning, they win, if they were still incorrect, they are informed and the answer is provided.

 Should the player find the correct answer at any point, they are provided with a +1 to their wins. If they're incorrect, the score does not change.

 ## License
 MIT

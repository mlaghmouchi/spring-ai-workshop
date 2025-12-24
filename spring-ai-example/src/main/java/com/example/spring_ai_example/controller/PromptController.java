package com.example.spring_ai_example.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PromptController {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PromptController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatClient = chatClientBuilder.build();
    }

    record MovieReviews(Movie[] movie_reviews) {
        enum Sentiment {
            POSITIVE, NEUTRAL, NEGATIVE
        }

        record Movie(Sentiment sentiment, String name) {
        }
    }

    @GetMapping("/moviereviews")
    public String getMovieReviews(@RequestParam String movieName, @RequestParam String movieReview) throws JsonProcessingException {
        MovieReviews movieReviews = chatClient
                .prompt()
                .system("""
						Classify movie reviews as positive, neutral or negative. Return
						valid JSON.
						""")
                .user(u -> u.text("""
						Review: "{movie_name}" is a {movie_review}
						JSON Response:
						""")
                        .param("movie_name", movieName)
                        .param("movie_review", movieReview)
                )
                .call()
                .entity(MovieReviews.class);
        return objectMapper.writeValueAsString(movieReviews);
    }
}
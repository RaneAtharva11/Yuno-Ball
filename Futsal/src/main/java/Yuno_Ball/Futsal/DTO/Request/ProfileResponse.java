package Yuno_Ball.Futsal.DTO.Request;

import java.math.BigDecimal;

// Shapes exactly the fields shown on your Profile Page wireframe:
// username, GOAT vote, title, IQ, plus the streak/accuracy stats that
// make a profile feel like a "football resume."
public record ProfileResponse(
        String username,
        String favoriteClub,
        String goatPlayerName,
        String titleName,
        BigDecimal footballIq,
        int currentStreak,
        int longestStreak,
        int totalPredictions,
        int correctPredictions
) {}

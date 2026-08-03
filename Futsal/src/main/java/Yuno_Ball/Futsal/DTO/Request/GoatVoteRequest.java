package Yuno_Ball.Futsal.DTO.Request;

// Sent when a user picks or changes their GOAT vote from the Profile
// Page. Just the internal player id - React gets this id from a
// player search/autocomplete box backed by PlayerRepository.
public record GoatVoteRequest(
        Long playerId
) {}

package Yuno_Ball.Futsal.DTO.Request;


// A Java record: a compact, immutable data carrier. Records auto-generate
// a constructor, getters (username() not getUsername()), equals/hashCode
// and toString - perfect for request/response DTOs that are just plain
// data with no behavior. This is what React's Sign Up form body
// deserializes into.
public record RegisterRequestDTO(
        String username,
        String email,
        String password,
        String favoriteClub
) {}

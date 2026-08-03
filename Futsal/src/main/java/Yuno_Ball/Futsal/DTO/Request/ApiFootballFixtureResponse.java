package Yuno_Ball.Futsal.DTO.Request;


import java.util.List;

// These records mirror API-FOOTBALL's actual JSON response shape for
// GET /fixtures. They exist ONLY to deserialize the raw API response -
// they are never returned from your own controllers (that's what
// MatchResponse, in dto/response, is for). Field names here must match
// API-FOOTBALL's JSON keys via Jackson's automatic snake_case mapping,
// or @JsonProperty where the casing doesn't line up cleanly.
//
// Check API-FOOTBALL's own docs for the exact current schema before
// relying on this verbatim - third-party API response shapes do change
// between plan tiers/versions, so treat this as the pattern to follow,
// not a guaranteed-accurate copy of their schema .

public class ApiFootballFixtureResponse {

    // Top-level wrapper every API-FOOTBALL endpoint returns.
    public record FixturesApiResponse(
            List<FixtureEntry> response
    ) {}

    public record FixtureEntry(
            FixtureInfo fixture,
            LeagueInfo league,
            TeamsInfo teams,
            GoalsInfo goals
    ) {}

    public record FixtureInfo(
            Long id,          // <- this is the apiFootballFixtureId you store
            String date,      // ISO timestamp string, parsed into LocalDateTime
            StatusInfo status
    ) {}

    public record StatusInfo(
            String shortCode  // e.g. "NS" (not started), "FT" (full time)
    ) {}

    public record LeagueInfo(
            Long id,
            String name
    ) {}

    public record TeamsInfo(
            TeamInfo home,
            TeamInfo away
    ) {}

    public record TeamInfo(
            Long id,
            String name,
            String logo
    ) {}

    public record GoalsInfo(
            Integer home,
            Integer away
    ) {}
}
package Yuno_Ball.Futsal.Integration;


import Yuno_Ball.Futsal.DTO.Request.ApiFootballFixtureResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;

// This is the ONLY class in your entire codebase that directly calls
// API-FOOTBALL's HTTP endpoints. Everything above this layer (services,
// controllers) works with your own Match/Team/Competition entities and
// never needs to know the API even exists. If API-FOOTBALL ever changes
// its response format, or you ever switch to a different sports data
// provider (SportRadar, Sportmonks, etc.), this is the only class that
// needs to change - nothing else in the app is affected.
@Component
@RequiredArgsConstructor
public class FootballApiClient {

    private final WebClient footballApiWebClient;

    // Fetches every fixture scheduled for a given date. Called by
    // FixtureSyncService (see below) on a schedule to pull in new
    // matches for your "Upcoming Matches" list.
    public List<ApiFootballFixtureResponse.FixtureEntry> getFixturesByDate(LocalDate date) {
        ApiFootballFixtureResponse.FixturesApiResponse response = footballApiWebClient.get()
                // API-FOOTBALL's actual query param is "date=YYYY-MM-DD".
                .uri(uriBuilder -> uriBuilder
                        .path("/fixtures")
                        .queryParam("date", date.toString())
                        .build())
                .retrieve()
                // Deserializes the JSON body straight into your DTO class -
                // Jackson (already on the classpath via Spring Web) maps
                // the JSON fields onto FixturesApiResponse's record fields.
                .bodyToMono(ApiFootballFixtureResponse.FixturesApiResponse.class)
                // .block() turns the reactive WebClient call into a plain
                // synchronous return value. This is a deliberate, pragmatic
                // choice for v1: your other services are synchronous, so
                // blocking here keeps the whole call chain simple. This
                // does hold a thread for the duration of the HTTP call -
                // fine at your current scale, worth revisiting only if you
                // hit real throughput problems later.
                .block();

        return response != null ? response.response() : List.of();
    }

    // Fetches the result of one specific fixture, by API-FOOTBALL's own
    // fixture ID. Called once a match's kickoff time has passed, to
    // check whether it has finished yet and pull its final score.
    public ApiFootballFixtureResponse.FixtureEntry getFixtureById(Long apiFootballFixtureId) {
        ApiFootballFixtureResponse.FixturesApiResponse response = footballApiWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/fixtures")
                        .queryParam("id", apiFootballFixtureId)
                        .build())
                .retrieve()
                .bodyToMono(ApiFootballFixtureResponse.FixturesApiResponse.class)
                .block();

        if (response == null || response.response().isEmpty()) {
            return null;
        }
        return response.response().get(0);
    }
}
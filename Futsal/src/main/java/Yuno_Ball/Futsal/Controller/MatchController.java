package Yuno_Ball.Futsal.Controller;


import Yuno_Ball.Futsal.DTO.Request.MatchResponse;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    // GET /api/matches/upcoming - powers the Dashboard's preview list.
    // No @RequestBody or path variable needed - this is a pure read
    // with no input beyond "who's asking" (handled by the JWT filter,
    // not by this method needing to know).
    @GetMapping("/upcoming")
    public ResponseEntity<List<MatchResponse>> getUpcomingMatches() {
        List<MatchResponse> response = matchService.getUpcomingMatches().stream()
                .map(MatchResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    // GET /api/matches?start=2026-07-29T00:00:00&end=2026-07-30T00:00:00
    // Powers "View More Matches" - @RequestParam pulls values straight
    // out of the query string. @DateTimeFormat tells Spring how to parse
    // the ISO date-time text into a LocalDateTime automatically.
    @GetMapping
    public ResponseEntity<List<MatchResponse>> getMatchesInWindow(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {

        List<MatchResponse> response = matchService.getMatchesInWindow(start, end).stream()
                .map(MatchResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    // GET /api/matches/5 - loads one specific match, e.g. when a user
    // clicks "Argentina vs Portugal" on the match list and lands on the
    // Prediction Page. {matchId} in the path maps to the @PathVariable below.
    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatch(@PathVariable Long matchId) {
        Match match = matchService.getById(matchId);
        return ResponseEntity.ok(MatchResponse.fromEntity(match));
    }
}

package Yuno_Ball.Futsal.Controller;


import Yuno_Ball.Futsal.DTO.Request.LeaderboardEntryDTO;
import Yuno_Ball.Futsal.Service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    // GET /api/leaderboard?limit=100
    // defaultValue makes "limit" optional - React can just call
    // GET /api/leaderboard with no query string for a sensible default.
    @GetMapping
    public ResponseEntity<List<LeaderboardEntryDTO>> getLeaderboard(
            @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(leaderboardService.getTopLeaderboard(limit));
    }
}

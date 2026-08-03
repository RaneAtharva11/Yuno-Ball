package Yuno_Ball.Futsal.Controller;


import Yuno_Ball.Futsal.Config.UserPrincipal;
import Yuno_Ball.Futsal.DTO.Request.GoatVoteRequest;
import Yuno_Ball.Futsal.Service.GoatVoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goat-vote")
@RequiredArgsConstructor
public class GoatVoteController {

    private final GoatVoteService goatVoteService;

    // POST /api/goat-vote - one endpoint handles both "cast a vote for
    // the first time" and "change my existing vote," since
    // castOrUpdateVote() is an upsert. React can call this same
    // endpoint every time the user changes their pick on the Profile
    // Page - no need for separate create/update endpoints.
    @PostMapping
    public ResponseEntity<Void> castVote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody GoatVoteRequest request) {

        goatVoteService.castOrUpdateVote(currentUser.getId(), request.playerId());
        return ResponseEntity.ok().build();
    }
}
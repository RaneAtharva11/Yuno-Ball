package Yuno_Ball.Futsal.Controller;

import Yuno_Ball.Futsal.Config.UserPrincipal;
import Yuno_Ball.Futsal.DTO.Request.PredictionRequestDTO;
import Yuno_Ball.Futsal.DTO.Request.PredictionResponse;
import Yuno_Ball.Futsal.Model.Prediction;
import Yuno_Ball.Futsal.Service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    // POST /api/predictions - matches the Prediction Page's single
    // "Confirm" button, submitting both the winner and score guess
    // together in one request body (PredictionRequest).
    //
    // @AuthenticationPrincipal injects whichever UserDetails object
    // JwtAuthenticationFilter placed into the SecurityContext for this
    // request. Casting to UserPrincipal (your own implementation) gives
    // access to the real database id - this is how the controller knows
    // WHO is predicting, without ever trusting a userId sent by the client.
    @PostMapping
    public ResponseEntity<PredictionResponse> submitPrediction(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody PredictionRequestDTO request) {

        Prediction saved = predictionService.submitPrediction(
                currentUser.getId(),
                request.getMatchId(),
                request.getPredictedWinner(),
                request.getPredictedHomeScore(),
                request.getPredictedAwayScore());

        return ResponseEntity.ok(PredictionResponse.fromEntity(saved));
    }

    // GET /api/predictions/me - powers "My Prediction Page": every
    // prediction the logged-in user has ever made, most recent first.
    @GetMapping("/me")
    public ResponseEntity<List<PredictionResponse>> getMyPredictions(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<PredictionResponse> response = predictionService
                .getPredictionHistory(currentUser.getId()).stream()
                .map(PredictionResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(response);
    }
}
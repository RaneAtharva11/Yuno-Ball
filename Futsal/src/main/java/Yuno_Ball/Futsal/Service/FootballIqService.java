package Yuno_Ball.Futsal.Service;

import Yuno_Ball.Futsal.Model.FootballIqHistory;
import Yuno_Ball.Futsal.Model.Title;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.FootballIqHistoryRepository;
import Yuno_Ball.Futsal.Repo.TitleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class FootballIqService {

    private final TitleRepository titleRepository;
    private final FootballIqHistoryRepository footballIqHistoryRepository;

    // Called synchronously, right inside MatchVerificationService, once
    // per affected user, immediately after that user's totalPredictions
    // and correctPredictions counters are updated for a newly-verified
    // match. Deliberately does NOT call userRepository.save() itself -
    // it only mutates the User object in memory. The caller
    // (MatchVerificationService) is already inside one @Transactional
    // method and saves the user once, after this method returns -
    // avoids two separate DB writes for one logical update.
    public void recalculateIq(User user) {

        BigDecimal newIq;

        // Guard against divide-by-zero for a user with 0 verified
        // predictions so far - without this check, totalPredictions=0
        // would throw an ArithmeticException the moment this method runs.
        if (user.getTotalPredictions() == 0) {
            newIq = BigDecimal.ZERO;
        } else {
            // Your agreed formula: (correct / total) * 100.
            // BigDecimal, not double - avoids floating point rounding
            // errors creeping into a value that drives public rankings.
            // scale=4 keeps intermediate division precise; the final
            // setScale(2, ...) below rounds it to a clean 2-decimal
            // display value (e.g. 66.67), matching the DECIMAL(6,2)
            // column in the database.
            BigDecimal correct = BigDecimal.valueOf(user.getCorrectPredictions());
            BigDecimal total = BigDecimal.valueOf(user.getTotalPredictions());
            newIq = correct.divide(total, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        user.setFootballIq(newIq);

        // Look up which title bracket this new IQ falls into (e.g.
        // "Ball Knower", "La Pulga") and cache it on the user, so the
        // profile page doesn't need to re-run this range check on
        // every single page view.
        Title matchedTitle = titleRepository.findTitleForIq(newIq).orElse(null);
        user.setCurrentTitle(matchedTitle);

        // Append-only log entry - captures this exact IQ value at this
        // exact moment, enabling an "IQ over time" trend graph later
        // without ever overwriting previous history.
        FootballIqHistory historyEntry = FootballIqHistory.builder()
                .user(user)
                .footballIq(newIq)
                .build();
        footballIqHistoryRepository.save(historyEntry);
    }
}
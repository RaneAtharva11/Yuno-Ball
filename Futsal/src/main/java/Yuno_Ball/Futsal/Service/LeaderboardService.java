package Yuno_Ball.Futsal.Service;


import Yuno_Ball.Futsal.DTO.Request.LeaderboardEntryDTO;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final UserRepository userRepository;

    // Users need at least this many verified predictions before they
    // appear on the leaderboard at all - otherwise someone who happens
    // to get their first 1-2 predictions right would show a misleading
    // 100.00 IQ and shoot straight to the top. This directly protects
    // your "consistency over luck" philosophy.
    private static final int MIN_PREDICTIONS_TO_RANK = 10;

    public List<LeaderboardEntryDTO> getTopLeaderboard(int limit) {
        // PageRequest.of(0, limit): page 0 (the first page), "limit"
        // rows per page - this is how Spring Data expresses "give me
        // the top N" without writing raw LIMIT/OFFSET SQL yourself.
        List<User> topUsers = userRepository.findLeaderboard(
                MIN_PREDICTIONS_TO_RANK, PageRequest.of(0, limit));

        // Since findLeaderboard already returns users sorted by IQ
        // descending, rank is simply this list's 1-based position -
        // no extra query or stored field needed.
        return java.util.stream.IntStream.range(0, topUsers.size())
                .mapToObj(i -> {
                    User u = topUsers.get(i);
                    return new LeaderboardEntryDTO(
                            i + 1,
                            u.getUsername(),
                            u.getFootballIq()
                           );
                })
                .toList();
    }
}
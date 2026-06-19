package org.example.services;

import org.example.model.LeaderboardEntry;
import java.util.List;

public interface IChatObserver {
    // Apelată doar când se modifică clasamentul (cineva a câștigat/pierdut)
    void leaderboardUpdated(List<LeaderboardEntry> newLeaderboard) throws ChatException;
}
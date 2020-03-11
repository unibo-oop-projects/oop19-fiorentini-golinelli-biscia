package it.unibo.biscia.utils.fileIO.leaderboard;

import it.unibo.biscia.core.Player;

import java.util.Map;

public interface Leaderboard {

    void update(Player player);

    Map<String, Integer> getScores();

}

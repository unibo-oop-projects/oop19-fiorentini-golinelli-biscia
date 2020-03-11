package it.unibo.biscia.utils.fileIO.leaderboard;

import it.unibo.biscia.core.Player;
import it.unibo.biscia.utils.fileIO.FileIO;
import it.unibo.biscia.utils.fileIO.FileIOImpl;

import java.util.Map;

public class LeaderboardImpl implements Leaderboard {

    private final FileIO fileIO;

    public LeaderboardImpl() {
        this.fileIO = new FileIOImpl("Leaderboard");
    }

    @Override
    public final void update(final Player player) {
        int currentScore = fileIO.getOrDefaultValue(player.getName(), Integer.class, 0).getSecond();
        if (currentScore <= player.getPoints()) {
            fileIO.add(player.getName(), player.getPoints());
        }
        fileIO.build();
    }

    @Override
    public final Map<String, Integer> getScores() {
        return null;
        // TODO: sei arrivato qui edvi aggiungere un metodo a FileIO per prendere tutte
        // le chiavi con i rispettivi contenuti da file.
    }

}

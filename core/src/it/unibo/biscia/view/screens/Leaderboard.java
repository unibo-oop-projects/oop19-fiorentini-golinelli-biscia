package it.unibo.biscia.view.screens;

import it.unibo.biscia.utils.fileIO.leaderboard.LeaderboardImpl;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/**
 * Leaderboard screen.
 * 
 * @see AbstractScreen
 * 
 *
 */
public class Leaderboard extends AbstractScreen {

    private final Table table;
    private final it.unibo.biscia.utils.fileIO.leaderboard.Leaderboard leaderboard;

    public Leaderboard() {
        this.table = new Table();
        this.leaderboard = new LeaderboardImpl();
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        leaderboard.getScores().forEach((p, s) -> {
            table.add(new Label(p, getSkin()));
            table.add(new Label(s.toString(), getSkin()));
            table.row();
        });
        this.getStage().addActor(table);
    }

}

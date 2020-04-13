package it.unibo.biscia.view.screens;

import it.unibo.biscia.core.Entity;
import it.unibo.biscia.core.EntityType;
import it.unibo.biscia.core.Level;
import it.unibo.biscia.core.Player;
import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.GenericEventSubject;
import it.unibo.biscia.events.GenericEventSubjectImpl;
import it.unibo.biscia.events.StateObserver;
import it.unibo.biscia.utils.fileio.leaderboard.Leaderboard;
import it.unibo.biscia.utils.fileio.leaderboard.LeaderboardImpl;
import it.unibo.biscia.view.View;
import it.unibo.biscia.view.actors.GameView;
import it.unibo.biscia.view.actors.GameViewImpl;
import it.unibo.biscia.view.actors.PlayerInfo;
import it.unibo.biscia.view.managers.MusicManager;
import it.unibo.biscia.view.managers.SoundManager;
import it.unibo.biscia.view.utils.PlayerOneProcessor;
import it.unibo.biscia.view.utils.PlayerProcessor;
import it.unibo.biscia.view.utils.PlayerTwoProcessor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/**
 * Main Implementation of {@link View}. It takes care of collecting user input
 * and implementing a {@link StateObserver}. It delegates the rendering of
 * objects part to {@link GameViewImpl}
 * 
 * @see GameView
 * @see PlayerProcessor
 *
 */
public class Game extends AbstractScreenImpl implements View {

    private final GenericEventSubject<ActionObserver> actionSubject;
    private final Map<Player, PlayerInfo> players;
    private final Table table;
    private boolean isPaused;
    private final GameView gameView;
    private final InputAdapter stateProcessor = new InputAdapter() {
        @Override
        public boolean keyDown(final int keycode) {
            switch (keycode) {
            case Keys.SPACE:
                actionSubject.notify(a -> a.pauseAndResume());
                break;
            case Keys.ESCAPE:
                if (isPaused) {
                    actionSubject.notify(a -> a.end());
                    musicMainTheme.stop();
                    getBiscia().setScreen(new MainMenu());
                }
                break;
            default:
                break;
            }
            return false;
        };
    };
    private final Leaderboard leaderboard;
    private final Music musicMainTheme;
    private final Sound soundEat;
    private final boolean music;
    private final boolean sounds;

    /**
     * A new Game Instance.
     * 
     * @param music  if the music should be turned on or off
     * @param sounds if the sounds should be turned on or off
     */
    public Game(final boolean music, final boolean sounds) {
        this.actionSubject = new GenericEventSubjectImpl<>();
        this.players = new HashMap<>();
        this.table = new Table();
        this.gameView = new GameViewImpl();
        this.getInputMultiplexer().addProcessor(stateProcessor);
        this.leaderboard = new LeaderboardImpl();
        this.musicMainTheme = this.getManager().get(MusicManager.MAIN_THEME.getPath(), Music.class);
        this.soundEat = this.getManager().get(SoundManager.EAT.getPath(), Sound.class);
        this.music = music;
        this.sounds = sounds;
    }

    @Override
    public final void show() {
        this.table.debugAll();
        this.table.setFillParent(true);
        this.table.top();
        this.getStage().addActor(table);
        if (this.music) {
            this.musicMainTheme.setLooping(true);
            this.musicMainTheme.play();
        }
    }

    @Override
    public final void render(final float delta) {
        this.gameView.getStage().act();
        this.gameView.getStage().draw();
        super.render(delta);
    }

    @Override
    public final void attachActionObserver(final ActionObserver observer) {
        this.actionSubject.attach(observer);
    }

    @Override
    public final void detachActionObserver(final ActionObserver observer) {
        this.actionSubject.detach(observer);
    }

    // TODO: fare una unica funzione per uscire che accomuna questa e il fatto
    // quando esci da solo
    @Override
    public final void gameOver() {
        players.keySet().stream().forEach(p -> leaderboard.update(p));
        Gdx.app.postRunnable(() -> this.getBiscia().setScreen(new MainMenu()));
    }

    @Override
    public final void newLevel(final Level level) {
        this.gameView.newLevel(level);
    }

    @Override
    public final void update(final List<Entity> entities) {
    }

    @Override
    public final void remove(final List<Entity> entities) {
        this.gameView.getEntityCrew().removeEntities(entities);
        if (this.sounds && entities.stream().map(Entity::getType).anyMatch(e -> e.equals(EntityType.FOOD))) {
            this.soundEat.play();
        }
    }

    @Override
    public final void add(final List<Entity> entities) {
        this.gameView.getEntityCrew().addEntities(entities);
    }

    @Override
    public final void updatePlayer(final Player player) {
        this.players.get(player).reset(player);
    }

    @Override
    public final void setPlayers(final List<Player> players) {
        players.stream().forEach(p -> this.players.put(p, new PlayerInfo(p, getSkin())));
        this.players.values().stream().forEachOrdered(pI -> this.table.add(pI).expandX().fill());
        this.getInputMultiplexer().addProcessor(new PlayerOneProcessor(players.get(0), actionSubject));
        if (players.size() == 2) {
            this.getInputMultiplexer().addProcessor(new PlayerTwoProcessor(players.get(1), actionSubject));
        }
        this.table.pack();
        this.gameView.setPosition(0, this.table.getHeight());
    }

    @Override
    public final void gamePause() {
        this.isPaused = true;
    }

    @Override
    public final void gameResume() {
        this.isPaused = false;
    }

    @Override
    public final void dispose() {
        this.gameView.dispose();
        super.dispose();
    }

}

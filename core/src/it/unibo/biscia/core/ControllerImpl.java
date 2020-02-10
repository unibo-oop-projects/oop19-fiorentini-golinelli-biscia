package it.unibo.biscia.core;

import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.GenericEventSubject;
import it.unibo.biscia.events.GenericEventSubjectImpl;
import it.unibo.biscia.events.StateObserver;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * a basic implementation of controller of game.
 *
 */
public final class ControllerImpl implements Controller, EntitiesObserver, ActionObserver {

    private final GenericEventSubject<StateObserver> stateSubject = new GenericEventSubjectImpl<>();
    private Controller.Speed speed;
    private volatile boolean pause = true;
    private final boolean increaseSpeed;
    private boolean started;
    private final List<CorePlayer> players = new LinkedList<>();
    private final Timer timer = new ControllerImpl.Timer();
    private final CoreLevel level = new CoreLevelImpl(Level.MIN_ROWS, Level.MIN_ROWS);

    /**
     * make a new controller.
     * 
     * @param players       list of names of players, must be > 0, uniqueness and
     *                      not empty or blank
     * @param initialSpeed  speed to start, {@value MIN_SPEED} to
     *                      {@value MAX_SPEED}, is the speed for all entities to
     *                      move
     * @param increaseSpeed if speed increase between levels
     */
    public ControllerImpl(final List<String> players, final Controller.Speed initialSpeed,
            final boolean increaseSpeed) {
        Objects.requireNonNull(players);
        if (players.isEmpty()) {
            throw new IllegalArgumentException("no player's names passed");
        }
        if (players.size() > players.stream().map(s -> s.hashCode()).distinct().count()) {
            throw new IllegalArgumentException("not unique player's names");
        }
        if (players.stream().filter(s -> s.isEmpty() || s.isBlank()).count() > 0) {
            throw new IllegalArgumentException("absent player name");
        }

        for (final String name : players) {
            this.players.add(this.createPlayer(name));
        }

        this.increaseSpeed = increaseSpeed;
        this.speed = initialSpeed;

    }

    @Override
    public void move(final Player player, final Direction direction) {
        // TODO Auto-generated method stub
        System.out.println(
                "move(Player=" + player + ", Direction=" + direction + " snake " + this.getSnakeByPlayer(player));
        verifyIsStarted();

    }

    @Override
    public void pauseAndResume() {
        System.out.println("pauseAndResume");
        verifyIsStarted();
        if (this.timer.isAlive()) {
            if (this.pause) {
                this.pause = false;
                this.stateSubject.notify(o -> o.resume());
            } else {
                this.pause = true;
                this.stateSubject.notify(o -> o.pause());
            }
        }
    }

    @Override
    public void attachStateObserver(final StateObserver observer) {
        stateSubject.attach(observer);

    }

    @Override
    public void detachStateObserver(final StateObserver observer) {
        stateSubject.detach(observer);
    }

    @Override
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(this.players.stream().map(p -> (Player) p).collect(Collectors.toList()));
    }

    @Override
    public void start() {
        if (this.started) {
            throw new IllegalStateException();
        }
        this.started = true;
        timer.start();
        stateSubject.notify(o -> o.pause());
        stateSubject.notify(o -> o.newLevel(this.level));
    }

    private Optional<Snake> getSnakeByPlayer(final Player player) {
        final Optional<CorePlayer> pl = this.players.stream().filter(p -> player.equals((Player) p)).findAny();
        if (pl.isPresent()) {
            return Optional.of(pl.get().getSnake());
        } else {
            return Optional.empty();
        }
    }

    private Optional<CorePlayer> getPlayerBySnake(final Snake snake) {
        return this.players.stream().filter(p -> p.getSnake().equals(snake)).findAny();
    }

    @Override
    public void dead(final Snake snake) {
        final Optional<CorePlayer> p = this.getPlayerBySnake(snake);
        if (p.isPresent()) {
            final CorePlayer pl = p.get();
            pl.dead();
            if (pl.getLives() == 0) {
                System.out.println("gameover");
                if (this.increaseSpeed) {
                    if (this.speed != Controller.Speed.MAX) {
                        this.speed = Controller.Speed.values()[this.speed.ordinal() + 1];
                    }
                }
            }
        }
    }

    @Override
    public void eat(final Snake snake, final Food food) {
        // TODO Auto-generated method stub

    }

    @Override
    public void moved(final Entity entity) {
        // TODO Auto-generated method stub

    }

    @Override
    public void removed(final Entity entity) {
        // TODO Auto-generated method stub

    }

    @Override
    public void added(final Entity entity) {
        // TODO Auto-generated method stub

    }

    private void clickTimer() {
        System.out.println("clickTimer");
        verifyIsStarted();
        if (this.speed != Controller.Speed.STATIC) {
            this.players.forEach(p -> p.getSnake().move());
        }
        this.level.performMovements();

    }

    private void verifyIsStarted() {
        if (!this.started) {
            throw new IllegalStateException();
        }
    }

    private final class Timer extends Thread {
        private static final int TIMER_SPEED = 200;

        @Override
        public void run() {
            while (!(this.isInterrupted())) {
                ControllerImpl.this.clickTimer();
                try {
                    sleep(TIMER_SPEED);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private CorePlayer createPlayer(final String name) {
        return new CorePlayer() {
            private int lives = Player.INITIAL_LIVES;
            private int points;
            private Snake snake;

            @Override
            public String getName() {
                return name;
            }

            @Override
            public int getPoints() {
                return this.points;
            }

            @Override
            public int getLives() {
                return this.lives;
            }

            @Override
            public Entity getEntity() {
                return (Entity) this.snake;
            }

            @Override
            public void dead() {
                this.lives--;
            }

            @Override
            public void addPoints(final int points) {
                this.points += points;
            }

            @Override
            public void setSnake(final Snake snake) {
                this.snake = snake;
            }

            @Override
            public Snake getSnake() {
                return this.snake;
            }

            @Override
            public String toString() {
                return "Player name=" + name + ", lives=" + this.lives + ", points=" + this.points;
            }

        };
    }
}

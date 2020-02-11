package it.unibo.biscia.core;

import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.GenericEventSubject;
import it.unibo.biscia.events.GenericEventSubjectImpl;
import it.unibo.biscia.events.StateObserver;

import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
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
    private final Map<CorePlayer, Optional<Direction>> players = new HashMap<>();
    private Timer timer;
    private final CoreLevel level = new CoreLevelImpl(Level.MIN_ROWS, Level.MIN_ROWS);
    private final Set<Entity> entityUpdated = new HashSet<>();
    private final Set<Entity> entityDeleted = new HashSet<>();
    private final Set<Entity> entityAdded = new HashSet<>();
    private final Set<Player> playerUpdated = new HashSet<>();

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
            this.players.put(this.createPlayer(name), Optional.empty());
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
        Optional<CorePlayer> op = this.players.keySet().stream().filter(p -> p.equals(player)).findAny();
        if (op.isEmpty()) {
            throw new InvalidParameterException();
        }
        this.players.put(op.get(), Optional.of(direction));

    }

    private void startTimer() {
        if (!Objects.isNull(this.timer) && !this.timer.stop) {
            this.timer.stopTimer();
        }
        this.timer = new ControllerImpl.Timer();
        this.pause = false;
        timer.start();
    }

    private void stopTimer() {
        this.pause = true;
        if (!Objects.isNull(this.timer)) {
            this.timer.stopTimer();
            try {
                this.timer.join();
            } catch (InterruptedException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            this.timer = new ControllerImpl.Timer();
        }

    }

    @Override
    public void pauseAndResume() {
        System.out.println("pauseAndResume actual pause is " + this.pause);
        verifyIsStarted();
        if (this.pause) {
            this.pause = false;
            this.stateSubject.notify(o -> o.resume());
            this.startTimer();
        } else {
            this.pause = true;
            this.stopTimer();
            this.stateSubject.notify(o -> o.pause());
        }
    }

    @Override
    public void end() {
        System.out.println("end");
        this.pause = true;
        this.timer.stopTimer();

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
        return Collections
                .unmodifiableList(this.players.keySet().stream().map(p -> (Player) p).collect(Collectors.toList()));
    }

    @Override
    public void start() {
        if (this.started) {
            throw new IllegalStateException();
        }
        this.pause = true;
        this.started = true;
        this.players.keySet().forEach(p -> this.addSnake(p));
        this.playerUpdated.clear();
        stateSubject.notify(o -> o.pause());
        stateSubject.notify(o -> o.newLevel(this.level));
    }

    private Optional<Snake> getSnakeByPlayer(final Player player) {
        final Optional<CorePlayer> pl = this.players.keySet().stream().filter(p -> player.equals((Player) p)).findAny();
        if (pl.isPresent()) {
            return Optional.of(pl.get().getSnake());
        } else {
            return Optional.empty();
        }
    }

    private Optional<CorePlayer> getPlayerBySnake(final Snake snake) {
        return this.players.keySet().stream().filter(p -> p.getSnake().equals(snake)).findAny();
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
        var op = this.getPlayerBySnake(snake);
        if (op.isPresent()) {
            op.get().addPoints(food.getValue());
            snake.eat(food.getValue());
            this.playerUpdated.add((Player) op.get());
        }
    }

    @Override
    public void moved(final Entity entity) {
        this.entityUpdated.add(entity);
    }

    @Override
    public void removed(final Entity entity) {
        this.entityDeleted.add(entity);
        if (entity instanceof Snake) {
            var op = this.getPlayerBySnake((Snake) entity);
            if (op.isPresent()) {
                addSnake(op.get());
            }

        }
    }

    private void addSnake(final CorePlayer p) {
        Snake snake = new SnakeImpl(this.level);
        level.addEntity((Entity) snake);
        p.setSnake(snake);
        this.playerUpdated.add((Player) p);
    }

    @Override
    public void added(final Entity entity) {
        this.entityAdded.add(entity);
    }

    private void clickTimer() {
        System.out.println("clickTimer " + System.currentTimeMillis());
        verifyIsStarted();
        if (this.speed != Controller.Speed.STATIC) {
            this.players.keySet().forEach(p -> p.getSnake().move());
        }
        this.level.performMovements();
        this.entityDeleted.forEach(d -> {
            if (this.entityAdded.contains(d)) {
                this.entityAdded.remove(d);
            }
            if (this.entityUpdated.contains(d)) {
                this.entityUpdated.remove(d);
            }
        });
        this.entityUpdated.forEach(u -> {
            if (this.entityUpdated.contains(u)) {
                this.entityUpdated.remove(u);
            }

        });
        if (!this.entityDeleted.isEmpty()) {
            this.stateSubject.notify(o -> o.remove(this.listFromSet(this.entityDeleted)));
            this.entityDeleted.clear();
        }
        if (!this.entityUpdated.isEmpty()) {
            this.stateSubject.notify(o -> o.update(this.listFromSet(this.entityUpdated)));
            this.entityUpdated.clear();
        }
        if (!this.entityAdded.isEmpty()) {
            this.stateSubject.notify(o -> o.remove(this.listFromSet(this.entityAdded)));
            this.entityAdded.clear();
        }
        this.playerUpdated.forEach(p -> this.stateSubject.notify(o -> o.updatePlayer((Player) p)));
        this.playerUpdated.clear();
    }

    private List<Entity> listFromSet(final Set<Entity> set) {
        final List<Entity> list = new ArrayList<>(set.size());
        for (var e : set) {
            list.add(e);
        }
        return list;
    }

    private void verifyIsStarted() {
        if (!this.started) {
            throw new IllegalStateException("game not started");
        } else {
            if (!Objects.isNull(this.timer) && this.timer.stop) {
                throw new IllegalStateException("game ended");
            }
        }
    }

    private final class Timer extends Thread {
        private static final int TIMER_SPEED = 200;
        private volatile boolean stop = false;

        public void stopTimer() {
            System.out.println("stop");
            this.stop = true;
        }

        @Override
        public void run() {
            while (!(this.isInterrupted() || this.stop)) {
                ControllerImpl.this.clickTimer();
                try {
                    sleep(TIMER_SPEED);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("end run");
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

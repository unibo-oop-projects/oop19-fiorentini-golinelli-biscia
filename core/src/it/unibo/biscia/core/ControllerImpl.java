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
import java.util.LinkedList;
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
public final class ControllerImpl implements Controller, ActionObserver {

    private final GenericEventSubject<StateObserver> stateSubject = new GenericEventSubjectImpl<>();
    private Controller.Speed speed;
    private volatile boolean pause = true;
    private final boolean increaseSpeed;
    private boolean started;
    private final Map<CorePlayer, Optional<Direction>> players = new HashMap<>();
    private Timer timer;
    private final CoreLevel level = new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);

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
    public ControllerImpl(final List<String> players, final int initialSpeed, final boolean increaseSpeed) {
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
        this.speed = Speed.NORMAL;

    }

    @Override
    public void move(final Player player, final Direction direction) {
        // TODO Auto-generated method stub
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
            /*
             * try { this.timer.join(); } catch (InterruptedException e) { // TODO
             * Auto-generated catch block e.printStackTrace(); }
             */
            this.timer = new ControllerImpl.Timer();
        }

    }

    @Override
    public void pauseAndResume() {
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
        this.players.forEach((p, s) -> {
            p.setSnake(new SnakeImpl(this.level));
            this.level.addEntity((Entity) p.getSnake());
        });
        this.level.addEntity(new FoodImpl(this.level, 1));
        this.pause = true;
        this.started = true;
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

    private void clickTimer() {
        final List<Boolean> gameOver = new LinkedList<>();
        verifyIsStarted();
        this.players.forEach((player, direction) -> {
            if (!Objects.isNull(player.getSnake()) && direction.isPresent()) {
                player.getSnake().setDirection(direction.get());
            }
        });
        List<Entity> moved = new LinkedList<>(this.level.performMovements());
        InteractionManager m = new InteractionManagerImpl(this.level, moved);
        Set<CorePlayer> playersUpdates = new HashSet<CorePlayer>();
        List<Entity> added = new LinkedList<>();
        m.getEat().forEach((snake, food) -> {
            this.level.removeEntity((Entity) food);
            var op = this.getPlayerBySnake(snake);
            if (op.isPresent()) {
                op.get().addPoints(food.getValue());
                snake.eat(food.getValue());
                playersUpdates.add(op.get());
            }
            if (food.getValue() < Food.MAX_VALUE) {
                Food newFood = new FoodImpl(this.level, food.getValue() + 1);
                this.level.addEntity(newFood);
                added.add((Entity) newFood);
            } else {
                // TO DOO new level if possible
                gameOver.add(true);
            }

        });
        m.getDead().forEach(snake -> {
            this.level.removeEntity((Entity) snake);
            var op = this.getPlayerBySnake(snake);
            if (op.isPresent()) {
                op.get().dead();
                if (op.get().getLives() > 0) {
                    Snake newSnake = new SnakeImpl(this.level);
                    op.get().setSnake(newSnake);
                    added.add((Entity) newSnake);
                    this.level.addEntity((Entity) newSnake);
                }
                playersUpdates.add(op.get());
            }
        });
        if (!m.getRemoved().isEmpty()) {
            this.stateSubject.notify(o -> o.remove(m.getRemoved()));
        }
        if (!m.getUpdated().isEmpty()) {
            this.stateSubject.notify(o -> o.update(m.getUpdated()));
        }
        if (!added.isEmpty()) {
            this.stateSubject.notify(o -> o.add(added));
        }

        /*
         * if (!this.entityAdded.isEmpty()) { this.stateSubject.notify(o ->
         * o.remove(this.listFromSet(this.entityAdded))); this.entityAdded.clear(); }
         */
        if (!playersUpdates.isEmpty()) {
            playersUpdates.forEach(p -> this.stateSubject.notify(o -> o.updatePlayer((Player) p)));
            if (playersUpdates.stream().filter(p -> p.getLives() == 0).findAny().isPresent()) {
                gameOver.add(true);
            }
        }
        if (!gameOver.isEmpty()) {
            this.stopTimer();
            this.stateSubject.notify(o -> o.gameOver());
        }
        /*
         * if (this.increaseSpeed) { if (this.speed != Controller.Speed.MAX) {
         * this.speed = Controller.Speed.values()[this.speed.ordinal() + 1]; } }
         */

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
        private static final int TIMER_SPEED = 100;
        private volatile boolean stop = false;

        public void stopTimer() {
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
            // System.out.println("end run");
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

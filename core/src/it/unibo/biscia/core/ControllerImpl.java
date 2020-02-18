package it.unibo.biscia.core;

import it.unibo.biscia.core.Player.PlayerManaged;
import it.unibo.biscia.events.ActionObserver;
import it.unibo.biscia.events.GenericEventSubject;
import it.unibo.biscia.events.GenericEventSubjectImpl;
import it.unibo.biscia.events.StateObserver;

import java.security.InvalidParameterException;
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
    private final boolean increaseSpeed;
    private volatile boolean pause = true;
    private boolean started;
    private final Map<Player.PlayerManaged, Optional<Direction>> players = new HashMap<>();
    private Timer timer;
    private LevelLoader levelLoader;
    private Level.LevelManaged level;
    private EntityFactory entityFactory;
    private InteractionManager interactionManager;
    private int intFodEnergy;
    private boolean gameOver = false;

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
        final String sep = System.getProperty("file.separator");
        this.levelLoader = new LevelLoaderImpl(
                System.getProperty("user.dir") + sep + ".." + sep + "core" + sep + "assets" + sep + "levels" + sep);
        if (initialSpeed < 0 || initialSpeed > Controller.MAX_SPEED) {
            throw new IllegalArgumentException();
        }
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
            this.players.put(new PlayerImpl(name), Optional.empty());
        }

        this.increaseSpeed = increaseSpeed;
        if (initialSpeed == 0) {
            this.speed = Speed.STATIC;
        } else {
            if (initialSpeed == Controller.MAX_SPEED) {
                this.speed = Speed.MAX;
            } else {
                this.speed = Speed.values()[Math.floorDiv(initialSpeed - 1, Speed.values().length) + 1];
            }
        }
    }

    @Override
    public void move(final Player player, final Direction direction) {
        verifyIsStarted();
        // accept command only out of pause
        if (!this.pause) {
            Optional<PlayerManaged> op = this.players.keySet().stream().filter(p -> p.equals(player)).findAny();
            if (op.isEmpty()) {
                throw new InvalidParameterException();
            }
            this.players.put(op.get(), Optional.of(direction));
        }
    }

    private void startTimer() {
        if (!Objects.isNull(this.timer) && !this.timer.stop) {
            this.timer.stopTimer();
        }
        int interval;

        if (this.speed.equals(Speed.STATIC)) {
            interval = ((Timer.MAX_TIMER_INTERVAL - Timer.MIN_TIMER_INTERVAL) / 2) + Timer.MIN_TIMER_INTERVAL;
        } else {
            if (this.speed.equals(Speed.MAX)) {
                interval = Timer.MIN_TIMER_INTERVAL;
            } else {
                interval = Speed.values().length - this.speed.ordinal() - 1;
                interval = ((Timer.MAX_TIMER_INTERVAL - Timer.MIN_TIMER_INTERVAL) / (Speed.values().length - 1))
                        * interval + Timer.MIN_TIMER_INTERVAL;
            }
        }
        this.pause = false;
        this.timer = new ControllerImpl.Timer(interval);
        timer.start();
    }

    private void stopTimer() {
        this.pause = true;
        if (!Objects.isNull(this.timer)) {
            this.timer.stopTimer();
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
        this.stopTimer();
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

    private void addSnakesAndFood() {
        this.players.forEach((p, s) -> {
            // p.setSnake(new SnakeImpl(this.level));
            if (Objects.isNull(p.getEntity())) {
                p.setDirectable(this.entityFactory.makeBabySnake(!this.speed.equals(Speed.STATIC)));
                this.level.addEntity((Entity) p.getDirectable());
            }
        });
        if (this.level.getEatables().size() == 0) {
            this.intFodEnergy++;
            this.level.addEntity(this.entityFactory.makeCasualFood(this.intFodEnergy));
        }
    }

    private void prepareNewLevel(final Level.LevelManaged level) {
        this.level = level;
        this.entityFactory = new EntityFactoryImpl(this.level);
        addSnakesAndFood();
        this.interactionManager = new InteractionManagerlImpl(this.level);
        this.pause = true;
        stateSubject.notify(o -> o.pause());
        stateSubject.notify(o -> o.newLevel(this.level));
    }

    @Override
    public void start() {
        if (this.started) {
            throw new IllegalStateException();
        }
        this.pause = true;
        this.started = true;
        this.prepareNewLevel(levelLoader.getFirstLevel());
    }

    private Optional<PlayerManaged> getPlayerBySnake(final Entity snake) {
        return this.players.keySet().stream().filter(p -> p.getDirectable().equals(snake)).findAny();
    }

    private void clickTimer() {
        final List<Boolean> gameOver = new LinkedList<>();
        final List<Level.LevelManaged> newLevel = new LinkedList<>();
        verifyIsStarted();
        // make a list of command from players
        Map<Entity, Direction> commands = new HashMap<>();
        this.players.entrySet().stream().filter(e -> e.getValue().isPresent())
                .filter(e -> !Objects.isNull(e.getKey().getDirectable()))
                .peek(e -> commands.put(e.getKey().getDirectable(), e.getValue().get()))
                .forEach(e -> e.setValue(Optional.empty()));

        if (!interactionManager.performMovement(commands)) {
            return;
        }
        Set<PlayerManaged> playersUpdates = new HashSet<PlayerManaged>();
        List<Entity> added = new LinkedList<>();
        this.interactionManager.getEat().forEach((snake, food) -> {
            this.level.removeEntity(food);
            var op = this.getPlayerBySnake(snake);
            if (op.isPresent()) {
                if (food instanceof Entity.Eatable && snake instanceof Entity.Eater) {
                    op.get().addPoints(((Entity.Eatable) food).getEnergy() * Player.POINTS_FOR_FOOD_ENERGY);
                    ((Entity.Eater) snake).eat(((Entity.Eatable) food).getEnergy());
                    playersUpdates.add(op.get());
                }
            }
            if (((Entity.Eatable) food).getEnergy() < Entity.Eatable.MAX_ENERGY) {
                Entity.Eatable newFood = this.entityFactory.makeCasualFood(((Entity.Eatable) food).getEnergy() + 1);
                this.level.addEntity(newFood);
                added.add((Entity) newFood);
            } else {
                newLevel.add(this.levelLoader.getNextLevel(this.level));
            }

        });
        this.interactionManager.getDead().forEach(snake -> {
            this.level.removeEntity(snake);
            var op = this.getPlayerBySnake(snake);
            if (op.isPresent()) {
                op.get().dead();
                op.get().addPoints(Player.POINTS_FOR_DEAD);
                if (op.get().getLives() > 0) {
                    Entity.Movable.Directable newSnake = this.entityFactory
                            .makeBabySnake(!this.speed.equals(Speed.STATIC));
                    op.get().setDirectable(newSnake);
                    added.add((Entity) newSnake);
                    this.level.addEntity((Entity) newSnake);
                }
                playersUpdates.add(op.get());
            }
        });
        if (!this.interactionManager.getRemoved().isEmpty()) {
            this.stateSubject.notify(o -> o.remove(this.interactionManager.getRemoved()));
        }
        if (!this.interactionManager.getUpdated().isEmpty()) {
            this.stateSubject.notify(o -> o.update(this.interactionManager.getUpdated()));
        }
        if (!added.isEmpty()) {
            this.stateSubject.notify(o -> o.add(added));
        }
        if (!playersUpdates.isEmpty()) {
            playersUpdates.forEach(p -> this.stateSubject.notify(o -> o.updatePlayer((Player) p)));
            if (playersUpdates.stream().filter(p -> p.getLives() == 0).findAny().isPresent()) {
                gameOver.add(true);
            }
        }

        if (!gameOver.isEmpty()) {
            this.stopTimer();
            this.gameOver = true;
            this.stateSubject.notify(o -> o.gameOver());
        } else {
            if (!newLevel.isEmpty()) {
                this.stopTimer();
                this.pause = true;
                if (this.increaseSpeed) {
                    if (this.speed != Controller.Speed.MAX) {
                        this.speed = Controller.Speed.values()[this.speed.ordinal() + 1];
                    }
                }
                this.prepareNewLevel(newLevel.get(0));
            }
        }
    }

    private void verifyIsStarted() {
        if (!this.started) {
            throw new IllegalStateException("game not started");
        } else {
            if (this.gameOver) {
                throw new IllegalStateException("game ended");
            }
        }
    }

    private final class Timer extends Thread {
        private static final int MIN_TIMER_INTERVAL = 30;
        private static final int MAX_TIMER_INTERVAL = 200;
        private volatile boolean stop = false;
        private final int interval;

        Timer(final int interval) {
            if (interval < MIN_TIMER_INTERVAL) {
                this.interval = MIN_TIMER_INTERVAL;
            } else {
                if (interval > MAX_TIMER_INTERVAL) {
                    this.interval = MAX_TIMER_INTERVAL;
                } else {
                    this.interval = interval;
                }
            }
        }

        public void stopTimer() {
            this.stop = true;
        }

        @Override
        public void run() {
            while (!(this.isInterrupted() || this.stop)) {
                ControllerImpl.this.clickTimer();
                try {
                    sleep(this.interval);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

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
    private boolean gameOver = false;
    private final Map<Player.PlayerManaged, Optional<Direction>> players = new HashMap<>();
    private Timer timer;
    private LevelLoader levelLoader;
    private Level.LevelManaged level;
    private EntityFactory entityFactory;
    private int intFodEnergy;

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
            synchronized (this.players) {
                this.players.put(op.get(), Optional.of(direction));
            }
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

    private List<Entity> addSnakeAndFood() {
        List<Entity> ret = new LinkedList<Entity>();
        this.players.forEach((p, s) -> {
            if (Objects.isNull(p.getEntity()) && p.getLives() > 0) {

                p.setDirectable(this.entityFactory.makeBabySnake(!this.speed.equals(Speed.STATIC)));
                this.level.addEntity((Entity) p.getDirectable());
                ret.add((Entity) p.getDirectable());
            }
        });
        if (this.level.getEntities().stream().filter(e -> e.getType().equals(EntityType.FOOD)).findAny().isEmpty()) {
            this.intFodEnergy++;
            var food = this.entityFactory.makeCasualFood(this.intFodEnergy);
            this.level.addEntity(food);
            ret.add((Entity) food);
        }
        return ret;
    }

    private List<Entity> prepareNewLevel(final Level.LevelManaged level) {
        this.level = level;
        this.entityFactory = new EntityFactoryImpl(this.level);
        this.players.keySet().forEach(p -> p.setDirectable(null));
        var ret = addSnakeAndFood();
        return ret;
    }

    @Override
    public void start() {
        if (this.started) {
            throw new IllegalStateException();
        }
        this.pause = true;
        this.started = true;
        this.prepareNewLevel(this.levelLoader.getFirstLevel());
        stateSubject.notify(o -> o.newLevel(this.level));
        this.players.keySet().forEach(p -> stateSubject.notify(o -> o.updatePlayer(p)));

    }

    private Optional<PlayerManaged> getPlayerBySnake(final Entity snake) {
        return this.players.keySet().stream().filter(p -> p.getDirectable().equals(snake)).findAny();
    }

    Set<PlayerManaged> killSnakes(final Set<Entity> entityRemoved) {
        Set<PlayerManaged> playersUpdates = new HashSet<PlayerManaged>();
        entityRemoved.forEach(remove -> {
            this.players.keySet().forEach(p -> {
                if (remove.equals(p.getEntity())) {
                    p.dead();
                    playersUpdates.add(p);
                }
            });
        });
        return playersUpdates;
    }

    private Set<Entity> removeAllFood() {
        Set<Entity> removeAllFood = new HashSet<>(this.level.getEntities().stream()
                .filter(e -> e.getType().equals(EntityType.FOOD)).collect(Collectors.toSet()));
        this.intFodEnergy = 0;
        removeAllFood.forEach(food -> this.level.removeEntity((Entity) food));
        return removeAllFood;
    }

    private Map<PlayerManaged, Entity> removeAllSnakes() {
        Map<PlayerManaged, Entity> removeAllSnakes = new HashMap<>();
        this.players.keySet().forEach(p -> {
            if (!Objects.isNull(p.getEntity())) {
                this.level.removeEntity(p.getEntity());
                removeAllSnakes.put(p, p.getEntity());
                p.removeDirectable();
            }
        });
        return removeAllSnakes;
    }

    private void sendEntityMessages(final Set<Entity> removed, final Set<Entity> updated, final Set<Entity> added) {
        if (!removed.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.remove(Collections.unmodifiableList(removed.stream().collect(Collectors.toList()))));
        }
        if (!updated.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.update(Collections.unmodifiableList(updated.stream().collect(Collectors.toList()))));
        }
        if (!added.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.add(Collections.unmodifiableList(added.stream().collect(Collectors.toList()))));
        }
    }

    private Set<PlayerManaged> getPlayerEat(final Map<Entity, Integer> eat) {
        return this.players.keySet().stream().filter(p -> eat.keySet().contains(p.getEntity()))
                .peek(p -> p.addPoints(eat.get(p.getEntity()) * Player.POINTS_FOR_FOOD_ENERGY))
                .collect(Collectors.toSet());
    }

    private Set<PlayerManaged> getPlayerDead(final Set<Entity> dead) {
        return this.players.keySet().stream().filter(p -> dead.contains(p.getEntity())).peek(p -> p.dead())
                .collect(Collectors.toSet());
    }

    private Set<PlayerManaged> getPlayerTrimmed(final Map<Entity, Integer> trimmed) {
        return this.players.keySet().stream().filter(p -> trimmed.keySet().contains(p.getEntity()))
                .peek(p -> p.addPoints(trimmed.get(p.getEntity()) * Player.POINTS_FOR_FOOD_ENERGY))
                .collect(Collectors.toSet());
    }

    private void clickTimer() {
        verifyIsStarted();
        Map<Entity.EntityManaged.Movable.Directable, Direction> commands = new HashMap<>();
        // make a list of command from players and reset previous command

        synchronized (this.players) {
            this.players.entrySet().stream().filter(e -> e.getValue().isPresent())
                    .filter(e -> !Objects.isNull(e.getKey().getDirectable()))
                    .peek(e -> commands.put(e.getKey().getDirectable(), e.getValue().get()))
                    .forEach(e -> e.setValue(Optional.empty()));
        }
        // perform movement and detect interactions
        InteractionManager interactionManager = this.level.getInteractionManager();
        if (!interactionManager.performMovement(commands)) {
            return;
        }
        final Set<PlayerManaged> playersUpdates = new HashSet<PlayerManaged>();
        boolean mangiato = (this.getPlayerEat(interactionManager.getEat()).stream().peek(p -> playersUpdates.add(p))
                .count() > 0);
        boolean morto = (this.getPlayerDead(interactionManager.getRemoved()).stream().peek(p -> playersUpdates.add(p))
                .count() > 0);
        this.getPlayerTrimmed(interactionManager.getTrimmed()).forEach(p -> playersUpdates.add(p));
        if (!(mangiato || morto)) {
            sendEntityMessages(interactionManager.getRemoved(), interactionManager.getUpdated(),
                    interactionManager.getUpdated());
        }
        final List<Boolean> gameOver = new LinkedList<>();
        final List<Level.LevelManaged> newLevel = new LinkedList<>();
        final Set<Entity> added = new HashSet<>();
        final Set<Entity> removed = new HashSet<>(interactionManager.getRemoved());
        final Set<Entity> updated = new HashSet<>(interactionManager.getUpdated());

        Set<PlayerManaged> playersDead = this.killSnakes(interactionManager.getRemoved());
        if (playersDead.size() > 0) {
            playersDead.forEach(p -> playersUpdates.add(p));
            if (playersDead.stream().filter(p -> p.getLives() == 0).findAny().isPresent()) {
                gameOver.add(true);
            } else {
                // remove all food and all snake
                this.intFodEnergy = 0;
                this.pause = true;
                this.stopTimer();
                newLevel.add(this.levelLoader.getLevel(this.level.getCardinal()));
                this.removeAllFood().forEach(e -> removed.add(e));
                this.removeAllSnakes().forEach((p, e) -> {
                    removed.add(e);
                    p.removeDirectable();
                });
                this.addSnakeAndFood().forEach(e -> added.add(e));
            }
        }
        if (gameOver.isEmpty()) {
            if (interactionManager.getRemoved().stream().filter(e -> e instanceof Entity.EntityManaged.Eatable)
                    .map(e -> (Entity.EntityManaged.Eatable) e)
                    .filter(food -> food.getEnergy() == Entity.EntityManaged.Eatable.MAX_ENERGY).findAny()
                    .isPresent()) {
                newLevel.add(this.levelLoader.getNextLevel(this.level));
                this.intFodEnergy = 0;
                if (this.increaseSpeed) {
                    if (this.speed != Controller.Speed.MAX) {
                        this.speed = Controller.Speed.values()[this.speed.ordinal() + 1];
                    }
                }
                this.prepareNewLevel(newLevel.get(0)).forEach(e -> {
                    added.add(e);
                });
            } else {
                this.addSnakeAndFood().forEach(e -> added.add(e));
            }
        }
        if (!(gameOver.isEmpty() && newLevel.isEmpty() && playersDead.isEmpty())) {
            this.stopTimer();
            this.pause = true;
        }
        if (!removed.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.remove(Collections.unmodifiableList(removed.stream().collect(Collectors.toList()))));
        }
        if (!updated.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.update(Collections.unmodifiableList(updated.stream().collect(Collectors.toList()))));
        }
        if (!added.isEmpty() && gameOver.isEmpty() && newLevel.isEmpty()) {
            this.stateSubject
                    .notify(o -> o.add(Collections.unmodifiableList(added.stream().collect(Collectors.toList()))));
        }
        if (gameOver.isEmpty() && newLevel.isEmpty()) {
            if (!playersUpdates.isEmpty()) {
                playersUpdates.forEach(p -> {
                    this.stateSubject.notify(o -> o.updatePlayer((Player) p));
                });
            }
        }
        if (!gameOver.isEmpty()) {
            this.gameOver = true;
            this.stateSubject.notify(o -> o.gameOver());
            return;
        }
        if (!newLevel.isEmpty()) {

            this.stateSubject.notify(o -> o.newLevel((Level) this.level));
            this.players.keySet().forEach(p -> this.stateSubject.notify(o -> o.updatePlayer((Player) p)));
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
        private static final int MIN_TIMER_INTERVAL = 10;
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

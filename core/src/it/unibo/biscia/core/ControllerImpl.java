package it.unibo.biscia.core;

import it.unibo.biscia.core.Player.PlayerManaged;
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
    private final Map<Player.PlayerManaged, Optional<Direction>> players = new HashMap<>();
    private Timer timer;
    private Level.CoreLevel level;
    private EntityFactory entityFactory;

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
        if (initialSpeed == 0) {
            this.speed = Speed.STATIC;
        } else {
            if (initialSpeed == 100) {
                this.speed = Speed.MAX;
            } else {
                this.speed = Speed.STATIC;
                int values = 100 / (Speed.values().length - 1);
                for (int i = 0; i < Speed.values().length; i++) {
                    if (i * values >= initialSpeed) {
                        this.speed = Speed.values()[i];
                    }
                }
            }

        }

    }

    @Override
    public void move(final Player player, final Direction direction) {
        // TODO Auto-generated method stub
        verifyIsStarted();
        Optional<PlayerManaged> op = this.players.keySet().stream().filter(p -> p.equals(player)).findAny();
        if (op.isEmpty()) {
            throw new InvalidParameterException();
        }
        this.players.put(op.get(), Optional.of(direction));

    }

    private void startTimer() {
        if (!Objects.isNull(this.timer) && !this.timer.stop) {
            this.timer.stopTimer();
        }
        int interval;

        if (!this.speed.equals(Speed.STATIC)) {
            interval = 400 / this.speed.ordinal();
        } else {
            interval = 400 / Speed.VERY_SLOW.ordinal();
        }
        this.timer = new ControllerImpl.Timer(interval);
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
            this.timer = new ControllerImpl.Timer(0);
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
        this.level = new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        entityFactory = new EntityFactoryImpl(this.level);
        this.level.setCardinal(1);
        this.players.forEach((p, s) -> {
            // p.setSnake(new SnakeImpl(this.level));
            p.setSnake(this.entityFactory.makeBabySnake());
            if (this.speed.equals(Speed.STATIC)) {
                ((Entity.Movable.Directable) p.getSnake()).setDirection(Optional.empty());
            }
            this.level.addEntity((Entity) p.getSnake());
        });
        this.level.addEntity(new FoodImpl(this.level, 1));
        this.pause = true;
        this.started = true;
        stateSubject.notify(o -> o.pause());
        stateSubject.notify(o -> o.newLevel(this.level));
    }

    private Optional<Entity> getSnakeByPlayer(final Player player) {
        final Optional<PlayerManaged> pl = this.players.keySet().stream().filter(p -> player.equals((Player) p))
                .findAny();
        if (pl.isPresent()) {
            return Optional.of(pl.get().getSnake());
        } else {
            return Optional.empty();
        }
    }

    private Optional<PlayerManaged> getPlayerBySnake(final Entity snake) {
        return this.players.keySet().stream().filter(p -> p.getSnake().equals(snake)).findAny();
    }

    private void clickTimer() {
        final List<Boolean> gameOver = new LinkedList<>();
        final List<Boolean> newLevel = new LinkedList<>();
        verifyIsStarted();
        if (!this.speed.equals(Speed.STATIC)) {
            for (var p : this.players.keySet()) {
                if (!Objects.isNull(p.getSnake()) && this.players.get(p).isEmpty()) {
                    Direction d = Direction.LEFT;
                    if (p.getSnake().getCells().size() > 1) {
                        for (Direction d1 : Direction.values()) {
                            if (this.level.getSideCell(p.getSnake().getCells().get(1), d1)
                                    .equals(p.getSnake().getCells().get(0))) {
                                d = d1;
                                break;
                            }
                        }
                    }
                    this.players.replace(p, Optional.of(d));
                }
            }
        }
        this.players.forEach((player, direction) -> {
            if (!Objects.isNull(player.getSnake()) && direction.isPresent()) {
                ((Entity.Movable.Directable) player.getSnake()).setDirection(direction);
            }
        });
        List<Entity> moved = new LinkedList<>(this.level.performMovements());
        if (this.speed.equals(Speed.STATIC)) {
            for (var p : this.players.keySet()) {
                this.players.replace(p, Optional.empty());
                if (!Objects.isNull(p.getSnake())) {
                    ((Entity.Movable.Directable) p.getSnake()).setDirection(Optional.empty());
                }
            }
        }
        InteractionManager m = new InteractionManagerImpl(this.level, moved);
        Set<PlayerManaged> playersUpdates = new HashSet<PlayerManaged>();
        List<Entity> added = new LinkedList<>();
        m.getEat().forEach((snake, food) -> {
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
                Entity.Eatable newFood = new FoodImpl(this.level, ((Entity.Eatable) food).getEnergy() + 1);
                this.level.addEntity(newFood);
                added.add((Entity) newFood);
            } else {
                if (this.level.getCardinal() < 10) {
                    newLevel.add(true);
                } else {
                    gameOver.add(true);
                }
            }

        });
        m.getDead().forEach(snake -> {
            this.level.removeEntity(snake);
            var op = this.getPlayerBySnake(snake);
            if (op.isPresent()) {
                op.get().dead();
                op.get().addPoints(Player.POINTS_FOR_DEAD);
                if (op.get().getLives() > 0) {
                    Entity.Movable.Directable newSnake = this.entityFactory.makeBabySnake();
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
        if (!playersUpdates.isEmpty()) {
            playersUpdates.forEach(p -> this.stateSubject.notify(o -> o.updatePlayer((Player) p)));
            if (playersUpdates.stream().filter(p -> p.getLives() == 0).findAny().isPresent()) {
                gameOver.add(true);
            }
        }

        if (!gameOver.isEmpty()) {
            this.stopTimer();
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
                while (!this.level.getEntities().isEmpty()) {
                    this.level.removeEntity(this.level.getEntities().get(0));
                }
                this.level.setCardinal(this.level.getCardinal() + 1);
                List<Cell> cells = this.level
                        .getCells().stream().filter(c -> c.getCol() == 0 || c.getCol() == this.level.getCols() - 1
                                || c.getRow() == 0 || c.getRow() == this.level.getRows() - 1)
                        .collect(Collectors.toList());
                Entity wall = new WallImpl(this.level, cells);
                this.level.addEntity(wall);

                this.players.keySet().forEach(player -> {
                    Entity.Movable.Directable newSnake = this.entityFactory.makeBabySnake();
                    player.setSnake(newSnake);
                    added.add((Entity) newSnake);
                    this.level.addEntity((Entity) newSnake);
                    this.players.put(player, Optional.empty());
                    Entity.Eatable newFood = new FoodImpl(this.level, 1);
                    this.level.addEntity(newFood);
                    added.add((Entity) newFood);
                });
                while (this.level.getWalls().size() < this.level.getCardinal() - 1) {
                    Entity food = new FoodImpl(this.level, 1);
                    this.level.addEntity(new WallImpl(this.level, food.getCells().get(0),
                            this.level.getWalls().size() + 1, Direction.RIGHT));
                }

                this.stateSubject.notify(o -> o.pause());
                this.stateSubject.notify(o -> o.newLevel(this.level));
            }
        }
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
        private static final int MIN_TIMER_SPEED = 10;
        private volatile boolean stop = false;
        private final int interval;

        Timer(final int interval) {
            if (interval < MIN_TIMER_SPEED) {
                this.interval = MIN_TIMER_SPEED;
            } else {
                this.interval = interval;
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
            // System.out.println("end run");
        }
    }

    private PlayerManaged createPlayer(final String name) {
        return new PlayerManaged() {
            private int lives = Player.INITIAL_LIVES;
            private int points;
            private Entity.Movable.Directable snake;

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
            public void setSnake(final Entity.Movable.Directable snake) {
                this.snake = snake;
            }

            @Override
            public Entity getSnake() {
                return (Entity) this.snake;
            }

            @Override
            public String toString() {
                return "Player name=" + name + ", lives=" + this.lives + ", points=" + this.points;
            }

        };
    }
}

package it.unibo.biscia.core;

import it.unibo.biscia.core.Player.PlayerManaged;

class PlayerImpl implements PlayerManaged {
    private final String name;
    private int lives = Player.INITIAL_LIVES;
    private int points;
    private Entity.Movable.Directable snake;

    /**
     * simple constructor by name.
     */
    PlayerImpl(final String name) {
        this.name = name;
    }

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
        this.points += Player.POINTS_FOR_DEAD;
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

}

package it.unibo.biscia.core;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * a simple implementation of sanake.
 */
final class SnakeImpl extends EntityAbstract
        implements Entity, Entity.Movable.Directable, Entity.Movable, Entity.Eater {
    private int increaseLength;
    private Optional<Direction> direction;

    /**
     * Make a new snake.
     * 
     * @param level level over live snake
     * @param cells cells to compose snake
     * @param name  name of snake
     */
    SnakeImpl(final Level.CoreLevel level, final List<Cell> cells) {
        super(level, cells);
        if (cells.size() == 1) {
            this.increaseLength = 1;
        } else {
            this.increaseLength = 0;
        }
        this.direction = Optional.of(this.getNaturalDirection());
    }

    /**
     * Make a new snake.
     * 
     * @param level level over live snake
     * @param cells cells to compose snake
     * @param name  name of snake
     */
    SnakeImpl(final Level.CoreLevel level) {
        this(level, Arrays.asList(level.getNewSnakePosition()));
    }

    @Override
    public boolean move() {
        if (this.direction.isEmpty()) {
            return false;
        }
        final Cell cell = super.getLevel().getSideCell(this.getCells().get(0), direction.get());
        // allow movement only if the movements is not on direction if second cell
        if (this.getCells().size() > 1) {
            final Cell secondCell = this.getCells().get(1);
            if (cell.equals(secondCell)) {
                return false;
            }
        }
        if (increaseLength > 0) {
            super.insertCell(0, cell);
            increaseLength--;
        } else {
            for (int i = this.getCells().size() - 1; i > 0; i--) {
                this.setCell(i, this.getCells().get(i - 1));
            }
            this.setCell(0, cell);
        }
        return true;
    }

    @Override
    public void setDirection(final Optional<Direction> direction) {
        // System.out.println("setDirection " + direction);
        if (direction.isPresent()) {
            if (this.getCells().size() > 1) {
                if (super.getLevel().getSideCell(this.getCells().get(0), direction.get())
                        .equals(this.getCells().get(1))) {
                    // System.out.println("setDirection FAIL");
                    return;
                }
            }
        }
        this.direction = direction;
    }

    @Override
    public void eat(final int energy) {
        increaseLength += energy;
    }

    @Override
    public Optional<Direction> getDirection() {
        return this.direction;
    }

    public Direction getNaturalDirection() {
        if (this.getCells().size() > 1) {
            for (Direction d : Direction.values()) {
                if ((this.getLevel().getSideCell(this.getCells().get(1), d)).equals(this.getCells().get(1))) {
                    return d;
                }
            }
        }
        return (this.getLevel().getSnakes().stream().filter(s -> !s.equals(this)).findAny().isEmpty() ? Direction.RIGHT
                : Direction.LEFT);
    }

    @Override
    public EntityType getType() {
        return EntityType.SNAKE;
    }

}

package it.unibo.biscia.core;

import java.util.Arrays;
import java.util.List;

/**
 * a simple implementation of sanake.
 */
final class SnakeImpl extends EntityAbstract implements Snake {
    private int increaseLength;
    private Direction direction;

    /**
     * Make a new snake.
     * 
     * @param level level over live snake
     * @param cells cells to compose snake
     * @param name  name of snake
     */
    SnakeImpl(final CoreLevel level, final List<Cell> cells) {
        super(level, cells);
        this.increaseLength = 0;
        if (cells.size() == 1) {
            this.direction = (level.getSnakes().isEmpty() ? Direction.RIGHT : Direction.LEFT);
            this.increaseLength = 1;
        } else {
            for (Direction d : Direction.values()) {
                if ((level.getSideCell(cells.get(1), d)).equals(cells.get(1))) {
                    this.direction = d;
                }
            }
        }
    }

    /**
     * Make a new snake.
     * 
     * @param level level over live snake
     * @param cells cells to compose snake
     * @param name  name of snake
     */
    SnakeImpl(final CoreLevel level) {
        this(level, Arrays.asList(level.getNewSnakePosition()));
    }

    @Override
    public boolean move() {
        final Cell cell = super.getLevel().getSideCell(this.getCells().get(0), direction);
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
    public void setDirection(final Direction direction) {
        // System.out.println("setDirection " + direction);
        if (this.getCells().size() > 1) {
            if (super.getLevel().getSideCell(this.getCells().get(0), direction).equals(this.getCells().get(1))) {
                // System.out.println("setDirection FAIL");
                return;
            }
        }
        this.direction = direction;
    }

    @Override
    public void eat(final int energy) {
        increaseLength += energy;
    }

    @Override
    public Direction getDirection() {
        return this.direction;
    }

}

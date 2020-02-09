package it.unibo.biscia.core;

import java.util.List;
/**
 * a simple implementation of sanake.
 */
final class SnakeImpl extends EntityAbstract implements Snake {
    private int increaseLength;
    private Direction direction;

    /**
     * Make a new snake.
     * @param level level over live snake 
     * @param cells cells to compose snake
     * @param name name of snake
     */
    SnakeImpl(final CoreLevel level, final List<Cell> cells) {
        super(level, cells);
    }

    @Override
    public boolean move() {
        final Cell cell = super.getLevel().getSideCell(this.getCells().get(0), direction);
        //allow movement only if the movemen is not on direction if second cell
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
            for (int i = this.getCells().size() - 1; i > 0; i++) {
                this.setCell(i, this.getCells().get(i - 1));
            }
            this.setCell(0, cell);
        }
        return true;
    }

    @Override
    public void setDirection(final Direction direction) {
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

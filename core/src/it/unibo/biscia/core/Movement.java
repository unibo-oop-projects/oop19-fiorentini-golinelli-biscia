package it.unibo.biscia.core;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * possible type of movement of a entity on the grid.
 *
 */
public enum Movement {
    /**
     * no movement.
     */
    NONE((final CoreLevel grid, final List<Cell> cells, final Direction direction) -> cells),
    /**
     * the first part (cell) of entity move on direction and other substitute the
     * position of previous part.
     */
    TRANSLATE((final CoreLevel grid, final List<Cell> cells, final Direction direction) -> {
        return cells.stream().map(
                cell -> grid.getCell(cell.getCol() + direction.getStepCol(), cell.getRow() + direction.getStepRow()))
                .collect(Collectors.toList());
    }),
    /**
     * all parts moved on direction.
     */
    SLITHER((CoreLevel grid, List<Cell> cells, Direction direction) -> {
        return IntStream.range(0, cells.size())
                .mapToObj(i -> (Cell) (i == 0 ? grid.getCell(cells.get(0).getCol() + direction.getStepCol(),
                        cells.get(0).getRow() + direction.getStepRow()) : cells.get(i - 1)))
                .collect(Collectors.toList());
    });

    private MovementStrategy strategy;

    Movement(final MovementStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * return the strategy to apply for moving a list of cells.
     * 
     * @return the strategy
     */
    public MovementStrategy getMovementStrategy() {
        return this.strategy;
    }
}

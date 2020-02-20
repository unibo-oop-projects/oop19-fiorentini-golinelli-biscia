package it.unibo.biscia.core;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * possible type of movement of a entity on the grid.
 *
 */
enum MovementType {

    /**
     * no movement.
     */
    NONE(false, false, true),
    /**
     * all parts moved on direction.
     */
    TRANSLATE(true, false, false),
    /**
     * the first part (cell) of entity move on direction and other substitute the
     * position of previous part.
     */
    SLITHER(true, true, false),
    /**
     * the first part (cell) of entity move on direction and other substitute the
     * position of previous part.
     */
    SLITHER_AND_STOP(true, true, true),;

    private Direction lastDirection;
    private final Entity.EntityManaged.Movable.MovementStrategy strategy;
    private final boolean stopAfterMove;
    private final boolean move;
    private final boolean slither;

    MovementType(final boolean move, final boolean slither, final boolean stopAfter) {
        this.move = move;
        this.slither = slither;
        this.stopAfterMove = stopAfter;
        if (this.move) {
            if (slither) {
                this.strategy = ((Level level, List<Cell> cells, Direction direction) -> IntStream
                        .range(0, cells.size())
                        .mapToObj(i -> (Cell) (i == 0 ? level.getCell(cells.get(0).getCol() + direction.getStepCol(),
                                cells.get(0).getRow() + direction.getStepRow()) : cells.get(i - 1)))
                        .collect(Collectors.toList()));
            } else {
                this.strategy = ((Level level, List<Cell> cells, Direction direction) -> cells.stream()
                        .map(cell -> level.getCell(cell.getCol() + direction.getStepCol(),
                                cell.getRow() + direction.getStepRow()))
                        .collect(Collectors.toList()));
            }
        } else {
            this.strategy = ((Level level, List<Cell> cells, Direction direction) -> cells);
        }
    }

    /**
     * apply the movement to list of cell.
     * 
     * @param level
     * @param cells
     * @param direction
     * @return
     */
    Entity.EntityManaged.Movable.MovementEffect move(final Level level, final List<Cell> cells,
            final Direction direction) {

        return new Entity.EntityManaged.Movable.MovementEffect() {

            @Override
            public Optional<Direction> getDirection() {
                if (stopAfterMove) {
                    return Optional.empty();
                }
                return Optional.of(direction);

            }

            @Override
            public List<Cell> getCells() {
                return strategy.move(level, cells, direction);
            }
        };
    }

    boolean acceptDirection(final Level level, final List<Cell> cells, final Optional<Direction> direction) {
        if (!this.move) {
            return false;
        }
        if (direction.isEmpty()) {
            if (this.slither) {
                return false;
            }
        } else {
            if (this.slither) {
                if (cells.size() > 1) {
                    Cell newCell = this.move(level, Arrays.asList(cells.get(0)), direction.get()).getCells().get(0);
                    if (newCell.equals(cells.get(1))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

}

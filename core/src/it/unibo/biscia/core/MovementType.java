package it.unibo.biscia.core;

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
    NONE(false, false, true, false),
    /**
     * all parts moved on direction.
     */
    TRANSLATE(true, false, false, true),
    /**
     * the first part (cell) of entity move on direction and other substitute the
     * position of previous part.
     */
    SLITHER(true, true, false, false),
    /**
     * the first part (cell) of entity move on direction and other substitute the
     * position of previous part.
     */
    SLITHER_AND_STOP(true, true, true, false);

    private final Entity.EntityManaged.Movable.MovementStrategy strategy;
    private final boolean stopAfterMove;
    private final boolean move;
    private final boolean avoidCrash;
    private final boolean slither;

    MovementType(final boolean move, final boolean slither, final boolean stopAfter, final boolean avoidCrash) {
        this.move = move;
        this.avoidCrash = avoidCrash;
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
     * @param cells     list of cells
     * @param direction
     * @return
     */
    Entity.EntityManaged.Movable.MovementEffect move(final Entity.EntityManaged.Movable entity,
            final Direction direction) {
        List<Cell> newCells = strategy.move(entity.getLevel(), entity.getCells(), direction);
        final boolean crash = entity.getLevel().getEntities().stream()
                // exclude itself
                .filter(e -> !entity.equals(e))
                // allow eater eat food
                .filter(e -> !(entity instanceof Entity.EntityManaged.Eater
                        && e instanceof Entity.EntityManaged.Eatable))
                // map to list o cells
                .flatMap(e -> e.getCells().stream()).distinct()
                // .filter(c -> !entity.getCells().contains(c))
                // any is present on new cells
                .filter(c -> newCells.contains(c)).findAny().isPresent();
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
                if (avoidCrash && crash) {
                    return entity.getCells();
                }
                return newCells;
            }
        };
    }

    boolean acceptDirection(final Entity.EntityManaged.Movable entity, final Optional<Direction> direction) {
        if (!this.move) {
            return false;
        }
        if (direction.isEmpty()) {
            if (this.slither) {
                return false;
            }
        } else {
            if (this.slither) {
                if (entity.getCells().size() > 1) {
                    Cell newCell = this.move(entity, direction.get()).getCells().get(0);
                    if (newCell.equals(entity.getCells().get(1))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

}

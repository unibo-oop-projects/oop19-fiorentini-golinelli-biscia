package it.unibo.biscia.core;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Is an entity of board, wall or biscia.
 *
 */
public interface Entity {

    /**
     * Get the ordered list of cells that compose the entity.
     * 
     * @return a list of cells
     */
    List<Cell> getCells();

    /**
     * define the type of entity.
     * 
     * @return the type of entity
     */
    EntityType getType();

    /**
     * add to Entity methods for perform movements.
     *
     */

    interface Movable extends Entity {
        /**
         * calling for move object.
         * 
         * @return true if movement is performed
         */
        boolean move();

        /**
         * get the direction for next movement.
         * 
         * @return the direction to move at next move
         */
        Optional<Direction> getDirection();

        /**
         * add to Movable methods for set direction of movement.
         *
         */
        interface Directable extends Movable {
            void setDirection(Optional<Direction> direction);
        }

        @FunctionalInterface
        interface MovementStrategy {

            /**
             * perform a movement on list of cells.
             * 
             * @param grid      space available for movement
             * @param cells     list of cells to move
             * @param direction direction of movement
             * @return the new list of cells moved
             */
            List<Cell> move(Level level, List<Cell> cells, Direction direction);

        }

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
            private final MovementStrategy strategy;
            private final boolean stopAfterMove;
            private final boolean move;
            private final boolean slither;

            MovementType(final boolean move, final boolean slither, final boolean stopAfter) {
                this.move = move;
                this.slither = slither;
                this.stopAfterMove = stopAfter;
                if (this.move) {
                    if (slither) {
                        this.strategy = ((Level level, List<Cell> cells,
                                Direction direction) -> IntStream.range(0, cells.size())
                                        .mapToObj(i -> (Cell) (i == 0
                                                ? level.getCell(cells.get(0).getCol() + direction.getStepCol(),
                                                        cells.get(0).getRow() + direction.getStepRow())
                                                : cells.get(i - 1)))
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
            List<Cell> move(final Level level, final List<Cell> cells, final Direction direction) {
                this.lastDirection = direction;
                return this.strategy.move(level, cells, direction);
            }

            Optional<Direction> getDirectionAfterMove() {
                if (this.stopAfterMove) {
                    return Optional.empty();
                }
                return Optional.of(this.lastDirection);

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
                            Cell newCell = this.move(level, Arrays.asList(cells.get(0)), direction.get()).get(0);
                            if (newCell.equals(cells.get(1))) {
                                return false;
                            }
                        }
                    }
                }
                return true;
            }

        }

    }

    /**
     * add to Entity the methods for eat food.
     *
     */
    interface Eater extends Entity {
        /**
         * calling for eat energy food.
         * 
         * @param energy energy supplies from food,
         */
        void eat(int energy);
    }

    /**
     * add to Entity the quantity of energy it provides.
     *
     */
    interface Eatable extends Entity {
        int MAX_ENERGY = 9;

        /**
         * The energy gained eating the food.
         * 
         * @return an integer value
         */
        int getEnergy();
    }
}

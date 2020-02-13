package it.unibo.biscia.core;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

interface MovementStrategy {

    /**
     * perform a movement on list of cells.
     * 
     * @param grid      space available for movement
     * @param cells     list of cells to move
     * @param direction direction of movement
     * @return the new list of cells moved
     */
    List<Cell> move(Level.LevelManaged level, List<Cell> cells, Direction direction);

    /**
     * possible type of movement of a entity on the grid.
     *
     */
    enum Movement {

        /**
         * no movement.
         */
        NONE((final Level.LevelManaged level, final List<Cell> cells, final Direction direction) -> cells),
        /**
         * all parts moved on direction.
         */
        TRANSLATE((final Level.LevelManaged level, final List<Cell> cells, final Direction direction) -> {
            return cells.stream().map(cell -> level.getCell(cell.getCol() + direction.getStepCol(),
                    cell.getRow() + direction.getStepRow())).collect(Collectors.toList());
        }),
        /**
         * the first part (cell) of entity move on direction and other substitute the
         * position of previous part.
         */
        SLITHER((final Level.LevelManaged level, List<Cell> cells, Direction direction) -> {
            return IntStream.range(0, cells.size())
                    .mapToObj(i -> (Cell) (i == 0 ? level.getCell(cells.get(0).getCol() + direction.getStepCol(),
                            cells.get(0).getRow() + direction.getStepRow()) : cells.get(i - 1)))
                    .collect(Collectors.toList());
        });

        private MovementStrategy strategy;

        Movement(final MovementStrategy strategy) {
            this.strategy = strategy;
        }

        /**
         * apply the movement to list of cell.
         * 
         * @param level
         * @param cells
         * @param direction
         * @return
         */
        public List<Cell> move(final Level.LevelManaged level, final List<Cell> cells, final Direction direction) {
            return this.strategy.move(level, cells, direction);
        }

        /**
         * describe a functional interface for strategy of movement of entities.
         */

    }

}

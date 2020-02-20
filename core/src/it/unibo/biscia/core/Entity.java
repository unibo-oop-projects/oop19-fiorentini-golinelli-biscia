package it.unibo.biscia.core;

import it.unibo.biscia.core.Level.LevelManaged;

import java.util.List;
import java.util.Optional;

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
     * Entity with addictional method from internal management.
     *
     */
    interface EntityManaged extends Entity {

        LevelManaged getLevel();

        /**
         * add to Entity methods for perform movements.
         *
         */
        interface Movable extends EntityManaged {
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
                 * @param level     space available for movement
                 * @param cells     list of cells to move
                 * @param direction direction of movement
                 * @return the new list of cells moved
                 */
                List<Cell> move(Level level, List<Cell> cells, Direction direction);
            }

            interface MovementEffect {

                List<Cell> getCells();

                Optional<Direction> getDirection();
            }

        }

        /**
         * add to Entity the methods for eat food.
         *
         */
        interface Eater extends EntityManaged {
            int INCREMENT_FOR_ENERGY = 3;

            /**
             * calling for eat energy food.
             * 
             * @param energy energy supplies from food,
             */
            void eat(int energy);

            /**
             * add a cell and reduce energy.
             * 
             * @param cell cell to add
             */
            boolean grow(Cell cell);

        }

        /**
         * add to Entity the quantity of energy it provides.
         *
         */
        interface Eatable extends EntityManaged {
            int MAX_ENERGY = 9;

            /**
             * The energy gained eating the food.
             * 
             * @return an integer value
             */
            int getEnergy();
        }

        /**
         * add to entity possibility of trim from cell to end of cells.
         *
         */
        interface Trimmable extends EntityManaged {
            void trim(Cell cell);
        }

    }

}

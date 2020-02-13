package it.unibo.biscia.core;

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
<<<<<<< HEAD
    default EntityType getType() {
        if (this instanceof Snake) {
            return EntityType.SNAKE;
        }
        if (this instanceof Food) {
            return EntityType.FOOD;
=======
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
>>>>>>> feature-loadlevel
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
        int MAX_ENERGY = 3;

        /**
         * The energy gained eating the food.
         * 
         * @return an integer value
         */
        int getEnergy();
    }
}

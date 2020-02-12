package it.unibo.biscia.core;

/**
 * Is a food for harvest points.
 *
 */
interface Food extends Entity {
    int MAX_VALUE = 9;

    /**
     * The point gained eating the food.
     * 
     * @return an integer value
     */
    int getValue();

    @Override
    default EntityType getType() {
        return EntityType.FOOD;
    }
}

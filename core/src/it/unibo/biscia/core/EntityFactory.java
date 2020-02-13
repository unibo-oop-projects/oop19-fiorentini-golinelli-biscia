package it.unibo.biscia.core;

import java.util.List;

/**
 * factory for entity on level.
 *
 */
interface EntityFactory {
    Entity makeBabySnake();

    Entity makeAdultSnake(List<Cell> cells);

    Entity makeCasualFood(int energy);

    Entity makeEdge();

    Entity makeLinearWall(Cell start, int length, Direction direction);

    Entity makeWall(List<Cell> cells);

}

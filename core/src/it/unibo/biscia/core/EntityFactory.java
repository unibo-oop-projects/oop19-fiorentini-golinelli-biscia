package it.unibo.biscia.core;

import java.util.List;

/**
 * factory for entity on level.
 *
 */
interface EntityFactory {
    Snake makeBabySnake();

    Snake makeAdultSnake(List<Cell> cells);

    Food makeCasualFood(int energy);

    Wall makeEdge();

    Wall makeLinearWall(Cell start, int length, Direction direction);

    Wall makeWall(List<Cell> cells);

}

package it.unibo.biscia.core;

import java.util.List;
import java.util.Optional;

/**
 * factory for entity on level.
 *
 */
interface EntityFactory {
    Entity.Movable.Directable makeBabySnake(boolean runEver);

    Entity.Movable.Directable makeAdultSnake(List<Cell> cells, int energy, Optional<Direction> direction,
            boolean runEver);

    Entity.Eatable makeCasualFood(int energy);

    Entity makeEdge();

    Entity makeLinearWall(Cell start, int length, Direction direction);

    Entity makeWall(List<Cell> cells);

}

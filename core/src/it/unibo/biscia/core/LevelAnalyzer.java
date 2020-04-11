package it.unibo.biscia.core;

import java.util.List;

/**
 * read various information from level.
 *
 */
interface LevelAnalyzer {

    List<Cell> getIntersectionsCells();

    List<EntityManaged> getIntersecatedEntity();

    List<EntityManaged.Eatable> getEatables();

    List<EntityManaged.Eater> getEater();

    List<EntityManaged.Movable> getMovables();

    List<EntityManaged.Movable.Directable> getDirectables();

    List<Entity> getEntityOfType(EntityType entityType);

    List<Cell> getOccupiedCells();

    List<EntityManaged> entitiesOnCell(Cell cell);

    List<EntityManaged> entitiesOnCells(List<Cell> cells);

    List<Cell> getFreeCells();

    List<Cell> getFreeAreas(int width, int height);

    List<Cell> getFreeSquares(int side);

    boolean isFreeCell(Cell cell);

    boolean isFreeArea(Cell cell, int width, int height);

    boolean isFreeSide(Cell cell, Direction direction, int length);

    Cell getNewSnakePosition();
}

package it.unibo.biscia.core;

import it.unibo.biscia.core.Entity.EntityManaged.Eatable;
import it.unibo.biscia.core.Entity.EntityManaged.Eater;
import it.unibo.biscia.core.Entity.EntityManaged.Movable;
import it.unibo.biscia.core.Entity.EntityManaged.Trimmable;
import it.unibo.biscia.core.Entity.EntityManaged.Movable.Directable;

import java.util.List;

/**
 * read various information from level.
 *
 */
public interface LevelAnalyzer {

    List<Entity.EntityManaged.Eatable> getEatables();

    List<Entity.EntityManaged.Eater> getEater();

    List<Entity.EntityManaged.Movable> getMovables();

    List<Entity.EntityManaged.Movable.Directable> getDirectables();

    List<Entity.EntityManaged.Trimmable> getTrimmables();

    List<Entity> getEntityOfType(EntityType entityType);

    List<Cell> getOccupiedCells();

    List<Entity> entitiesOnCell(Cell cell);

    List<Entity> entitiesOnCells(List<Cell> cells);

    List<Cell> getFreeCells();

    List<Cell> getFreeAreas(int width, int height);

    List<Cell> getFreeSquares(int side);

    boolean isFreeCell(Cell cell);

    boolean isFreeArea(Cell cell, int width, int height);

    boolean isFreeSide(Cell cell, Direction direction, int length);

    Cell getNewSnakePosition();
}
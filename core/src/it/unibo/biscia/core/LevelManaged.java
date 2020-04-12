package it.unibo.biscia.core;

import java.util.List;

/**
 * Additional functions for internal use.
 *
 */
interface LevelManaged extends Level {

    void setCardinal(int cardinal);

    List<EntityManaged> getEntitiesManaged();

    /**
     * return the full sequences of cells.
     * 
     * @return list of all cells grid
     */
    List<Cell> getCells();

    /**
     * for require a delimited subset of cells of level.
     * 
     * @param cell   cell of start or area
     * @param width  width of area
     * @param height height of area
     * @return a list with all cells of area definited
     */
    List<Cell> getArea(Cell cell, int width, int height);

    /**
     * for require a delimited subset of cells of level.
     * 
     * @param cell1 cell of first corner of area
     * @param cell2 cell of second corner of area
     * @return a list with all cells of area definited
     */
    List<Cell> getArea(Cell cell1, Cell cell2);

    /**
     * add entity to a level. If the cells of new entity is occpupies then throw
     * IllegalArgumentException.
     * 
     * @param entity entity to add
     */
    void addEntity(EntityManaged entity);

    /**
     * remove entity to level.
     * 
     * @param entity entity to remove
     */
    void removeEntity(EntityManaged entity);

    /**
     * the specialized interface that expose method for analyze this level.
     * 
     * @return a level analyzer
     */
    LevelAnalyzer getAnalyzer();

    /**
     * the specialized interface that expose method for moveing entity ad manage his
     * interactions.
     * 
     * @return a manager of interactions
     */

    InteractionManager getInteractionManager();
}

package it.unibo.biscia.core;

import java.util.List;

/**
 * Level board of game, contain elements (wall, snake and food) over a simple
 * grid of cells.
 *
 */
public interface Level {
    /**
     * min number of columns.
     */
    int MIN_COLS = 80;
    /**
     * min number of rows.
     */
    int MIN_ROWS = 50;

    /**
     * the number of current level.
     * 
     * @return a integer
     */
    int getCardinal();

    /**
     * Getting a list of elements on board.
     * 
     * @return the entities contained on board
     */
    List<Entity> getEntities();

    /**
     * Get the numbers of columns on board.
     * 
     * @return a number positive
     */
    int getCols();

    /**
     * Get the numbers of rows on board.
     * 
     * @return a number positive
     */
    int getRows();

    /**
     * Get a single cell on board.
     * 
     * @param col index of column
     * @param row index of row
     * @return a single cell at coordinate indicated
     */
    Cell getCell(int col, int row);

    /**
     * return the cell to the side of passed cell.
     * 
     * @param col       column index of cell to start
     * @param row       row index of cell to start
     * @param direction side to request
     * @return cell at side indicated
     */
    Cell getSideCell(int col, int row, Direction direction);

    /**
     * return the cell to the side of passed cell.
     * 
     * @param cell      cell to start
     * @param direction side to request
     * @return cell at side indicated
     */
    Cell getSideCell(Cell cell, Direction direction);

}

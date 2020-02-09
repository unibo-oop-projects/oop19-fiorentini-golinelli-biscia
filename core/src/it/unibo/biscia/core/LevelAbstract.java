package it.unibo.biscia.core;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * implement simple grid.
 * package protected 
 *
 */
abstract class LevelAbstract implements Level {

    private final int cols;
    private final int rows;
    private int cardinal;
    private final Set<Entity> entities = new HashSet<>();

    /**
     * basic initializer.
     * @param cols number of columns
     * @param rows number of columns
     */
    protected LevelAbstract(final int cols, final int rows) {
        if (cols <= 0 || rows <= 0) {
            throw new IllegalArgumentException();
        }
        this.cols = cols;
        this.rows = rows;
    }

    @Override
    public final int getCols() {
        return this.cols;
    }

    @Override
    public final int getRows() {
        return this.rows;
    }

    /**
     * if coord exceed max o is minor of zero return a value for loop to other side. 
     * @param coord just coordinate
     * @param max upper bound (not included)
     * @return
     */
    private int rotateCoord(final int coord, final int max) {
        int c = coord;
        while (c < 0) {
            c = c + max;
        }
        return c % max;
    }

    protected int rotateRow(final int row) {
        return this.rotateCoord(row, this.rows);
    }

    protected int rotateCol(final int col) {
        return this.rotateCoord(col, this.cols);
    }

    /**
     * subclass can use this for his toString().
     * @return String description of object
     */
    @Override
    public String toString() {
        return "Level [" + cols + ", " + rows + "]";
    }

    protected void setCardinal(final int cardinal) {
        this.cardinal = cardinal;
    }

    @Override
    public int getCardinal() {
        return this.cardinal;
    }

    @Override
    public List<Entity> getEntities() {
        return Collections.unmodifiableList(this.entities.stream()
                .collect(Collectors.toList()));
    }

    protected final void addEntityToSet(final Entity entity) {
        this.entities.add(entity);
    }

    protected final void removeEntityFromSet(final Entity entity) {
        this.entities.remove(entity);
    }

}

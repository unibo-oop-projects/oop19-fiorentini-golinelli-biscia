package it.unibo.biscia.core;

import it.unibo.biscia.core.Level.LevelManaged;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

abstract class EntityAbstract implements Entity {

    private final List<Cell> cells;
    private final Level.LevelManaged level;

    /**
     * the list of cells (required not empty) do not contains duplicate, else throw
     * IllegalArgumentException.
     * 
     * @param cells list of cell that compose entity
     */
    protected EntityAbstract(final Level.LevelManaged level, final List<Cell> cells) {
        this.level = level;
        this.cells = validateCells(cells);
    }

    /**
     * create a entity of length and direction indicated from start cell.
     * 
     * @param startCell first cell of etity
     * @param length    length of entity
     * @param direction direction to develop
     */
    protected EntityAbstract(final Level.LevelManaged level, final Cell startCell, final int length,
            final Direction direction) {
        this.level = level;
        this.cells = validateCells(Stream.iterate(startCell, c -> this.level.getSideCell(c, direction)).limit(length)
                .collect(Collectors.toList()));
    }

    private List<Cell> validateCells(final List<Cell> cells) {
        Objects.requireNonNull(cells);
        if (cells.isEmpty()) {
            throw new IllegalArgumentException("cells needed");
        }
        if (cells.size() > 1 && cells.size() > cells.stream().distinct().count()) {
            throw new IllegalArgumentException("duplicate cells not allowed");
        }
        return cells.stream().collect(Collectors.toList());

    }

    /**
     * for derivated class, to known level.
     * 
     * @return
     */
    protected final LevelManaged getLevel() {
        return this.level;
    }

    /**
     * for changing a single cell (for changeable Entity).
     * 
     * @param index index of cell to change
     * @param cell  new Cell
     */
    protected void setCell(final int index, final Cell cell) {
        this.cells.set(index, cell);
    };

    /**
     * add cell to end of entity (for changeable Entity).
     * 
     * @param cell new Cell
     */
    protected void addCell(final Cell cell) {
        this.cells.add(cell);
    }

    /**
     * insert changing a single cell to a specific position(for changeable Entity).
     * 
     * @param index index of cell to change
     * @param cell  new Cell
     */
    protected void insertCell(final int index, final Cell cell) {
        this.cells.add(index, cell);
    }

    @Override
    public final List<Cell> getCells() {
        return Collections.unmodifiableList(this.cells);
    }

    protected String getSpecialTypeEntityName() {
        return "";
    }

    @Override
    public final String toString() {
        final StringBuffer s = new StringBuffer(this.getType().name());
        if (this.getSpecialTypeEntityName().length() > 0) {
            s.append(' ' + this.getSpecialTypeEntityName());
        }
        s.append(' ' + cells.toString());
        return s.toString();
    }

}

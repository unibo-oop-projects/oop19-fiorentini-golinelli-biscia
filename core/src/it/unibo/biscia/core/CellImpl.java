package it.unibo.biscia.core;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

final class CellImpl implements SmartCell {
    private final int col;
    private final int row;
    private final int hashCache;
    private String toStringCache;
    private LevelManaged level;

    /**
     * basic constructor.
     * 
     * @param level level over is this cell
     * @param col   positive column index of cell
     * @param row   positive row index of cell
     */
    CellImpl(final int col, final int row) {
        if (col < 0 || row < 0) {
            throw new IllegalArgumentException();
        }
        this.col = col;
        this.row = row;
        if (this.col == this.row) {
            this.hashCache = (this.col + 1) * (this.col + 1);
        } else {
            if (this.col > this.row) {
                this.hashCache = this.col * this.col + this.row * 2 + 1;
            } else {
                this.hashCache = this.row * this.row + this.col * 2 + 2;
            }
        }
    }

    /**
     * basic constructor.
     * 
     * @param level level over is this cell
     * @param col   positive column index of cell
     * @param row   positive row index of cell
     */
    CellImpl(final LevelManaged level, final int col, final int row) {
        this(col, row);
        this.level = level;
    }

    @Override
    public int getCol() {
        return this.col;
    }

    @Override
    public int getRow() {
        return this.row;
    }

    @Override
    public int hashCode() {
        return this.hashCache;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (Objects.isNull(obj)) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        return ((Cell) obj).hashCode() == this.hashCache;
    }

    @Override
    public String toString() {
        if (Objects.isNull(this.toStringCache)) {
            this.toStringCache = "[" + col + ", " + row + "]";
        }
        return this.toStringCache;
    }

    @Override
    public SmartCell geSideCell(final Direction direction) {
        if (Objects.isNull(this.level)) {
            int col = this.getCol() + direction.getStepCol();
            int row = this.getRow() + direction.getStepRow();
            if (col < 0) {
                col = LevelManaged.MIN_COLS;
            }
            if (row < 0) {
                row = LevelManaged.MIN_ROWS;
            }
            return new CellImpl(col, row);
        }
        return this.level.getSideCell(this, direction);
    }

    @Override
    public Set<EntityManaged> getContainedEntities() {
        if (Objects.isNull(this.level)) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(this.level.getEntitiesManaged().stream()
                .filter(e -> e.getCells().contains(this)).collect(Collectors.toSet()));
    }
}

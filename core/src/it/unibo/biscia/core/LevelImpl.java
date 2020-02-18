package it.unibo.biscia.core;

import it.unibo.biscia.core.Entity.EntityManaged.Movable;
import it.unibo.biscia.core.Level.LevelManaged;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

class LevelImpl implements LevelManaged {

    private int level;
    private final List<List<Cell>> cells;

    private final int cols;
    private final int rows;
    private int cardinal;
    private final Set<Entity> entities = new HashSet<>();

    /**
     * basic constructor for empty board at min size.
     */
    protected LevelImpl() {
        this(Level.MIN_COLS, Level.MIN_ROWS);
    }

    /**
     * basic constructor for empty board.
     * 
     * @param cols number of columns
     * @param rows number of rows
     */
    protected LevelImpl(final int cols, final int rows) {
        if (cols <= 0 || rows <= 0) {
            throw new IllegalArgumentException();
        }
        this.cols = cols;
        this.rows = rows;
        this.level = 0;
        this.cells = IntStream.range(0, cols).mapToObj(
                c -> IntStream.range(0, rows).mapToObj(r -> (Cell) new CellImpl(c, r)).collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    /**
     * basic constructor for empty board.
     * 
     * @param cols     number of columns
     * @param rows     number of rows
     * @param entities to start
     */
    protected LevelImpl(final int cols, final int rows, final List<Entity> entities) {
        this(cols, rows);
        for (final var entity : entities) {
            this.addEntity(entity);
        }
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
     * 
     * @param coord just coordinate
     * @param max   upper bound (not included)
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

    @Override
    public int getCardinal() {
        return this.cardinal;
    }

    @Override
    public List<Entity> getEntities() {
        return Collections.unmodifiableList(this.entities.stream().collect(Collectors.toList()));
    }

    @Override
    public void setCardinal(final int cardinal) {
        this.cardinal = cardinal;
    }

    protected final void setLevel(final int level) {
        this.level = level;
    }

    @Override
    public final void addEntity(final Entity entity) {
        final var occ = this.getOccupiedCells().stream().distinct().collect(Collectors.toSet());
        entity.getCells().forEach(c -> {
            if (occ.contains(c)) {
                throw new IllegalArgumentException();
            }
        });

        this.entities.add(entity);
    }

    @Override
    public String toString() {
        return "Board [level=" + this.level + ", Cols=" + this.getCols() + ", Rows=" + this.getRows() + " Entities="
                + this.getEntities() + "]";
    }

    @Override
    public final List<Cell> getCells() {
        return Collections.unmodifiableList(this.cells.stream().flatMap(l -> l.stream()).collect(Collectors.toList()));
    }

    @Override
    public Cell getCell(final int col, final int row) {
        return this.cells.get(this.rotateCol(col)).get(this.rotateRow(row));
    }

    @Override
    public List<Entity> entitiesOnCells(final List<Cell> cells) {
        return Collections.unmodifiableList(
                cells.stream().flatMap(c -> this.entitiesOnCell(c).stream()).distinct().collect(Collectors.toList()));
    }

    @Override
    public final List<Entity> entitiesOnCell(final Cell cell) {
        return Collections.unmodifiableList(
                this.getEntities().stream().filter(e -> e.getCells().contains(cell)).collect(Collectors.toList()));
    }

    @Override
    public final List<Cell> getOccupiedCells() {
        return Collections.unmodifiableList(this.getEntities().stream().flatMap(e -> e.getCells().stream()).distinct()
                .collect(Collectors.toList()));
    }

    @Override
    public final List<Cell> getFreeCells() {
        final var occ = this.getOccupiedCells();
        return Collections.unmodifiableList(
                this.getCells().stream().filter(c -> !(occ.contains(c))).collect(Collectors.toList()));
    }

    @Override
    public final List<Entity.EntityManaged.Eatable> getEatables() {
        return this.entities.stream().filter(e -> e instanceof Entity.EntityManaged.Eatable)
                .map(e -> (Entity.EntityManaged.Eatable) e).collect(Collectors.toList());
    }

    @Override
    public List<Entity.EntityManaged.Eater> getEater() {
        return this.entities.stream().filter(e -> e instanceof Entity.EntityManaged.Eater)
                .map(e -> (Entity.EntityManaged.Eater) e).collect(Collectors.toList());
    }

    @Override
    public final List<Entity> getWalls() {

        return this.entities.stream().filter(e -> !(e instanceof Entity.EntityManaged.Eatable))
                .filter(e -> !(e instanceof Entity.EntityManaged.Movable.Directable)).collect(Collectors.toList());

    }

    @Override
    public final void removeEntity(final Entity entity) {
        this.entities.remove(entity);
    }

    @Override
    public final Cell getSideCell(final int col, final int row, final Direction direction) {
        return this.getCell(col + direction.getStepCol(), row + direction.getStepRow());
    }

    @Override
    public final Cell getSideCell(final Cell cell, final Direction direction) {
        return this.getSideCell(cell.getCol(), cell.getRow(), direction);
    }

    private boolean isFreeNearest(final Cell cell) {
        Set<Cell> occ = this.getOccupiedCells().stream().collect(Collectors.toSet());
        for (int c = -1; c < 2; c++) {
            for (int r = -1; r < 2; r++) {
                if (occ.contains(this.getCell(cell.getCol() + c, cell.getRow() + r))) {
                    return false;
                }

            }
        }
        return true;
    }

    @Override
    public final Cell getNewSnakePosition() {
        Cell cell;
        if (!this.getDirectables().isEmpty()) {
            cell = this.getCell(this.getCols() / 3 / 2, this.getRows() / 2);
        } else {
            cell = this.getCell(this.getCols() / 3, this.getRows() / 2);
        }
        if (!this.getOccupiedCells().contains(cell)) {
            if (this.isFreeNearest(cell)) {
                return cell;
            }
        }
        List<Cell> cells = this.getFreeCells();
        List<Cell> cellsFree;
        cellsFree = cells.stream().filter(c -> this.isFreeNearest(c)).collect(Collectors.toList());
        if (cellsFree.isEmpty()) {
            cellsFree = cells.stream().filter(c -> cells.contains(this.getSideCell(c, Direction.LEFT)))
                    .filter(c -> cells.contains(this.getSideCell(c, Direction.RIGHT))).collect(Collectors.toList());
        }
        if (cellsFree.isEmpty()) {
            cellsFree = cells;
        }
        Random random = new Random();
        return cells.get(random.nextInt(cells.size()));
    }

    @Override
    public List<Movable> getMovables() {
        return this.entities.stream().filter(e -> e instanceof Entity.EntityManaged.Movable)
                .map(e -> (Entity.EntityManaged.Movable) e).collect(Collectors.toList());

    }

    @Override
    public List<Entity.EntityManaged.Movable.Directable> getDirectables() {
        return this.getMovables().stream().filter(e -> e instanceof Entity.EntityManaged.Movable.Directable)
                .map(e -> (Entity.EntityManaged.Movable.Directable) e).collect(Collectors.toList());
    }

    @Override
    public List<Cell> getFreeAreas(final int width, final int height) {
        return this.getCells().stream().filter(c -> this.isFreeArea(c, width, height)).collect(Collectors.toList());
    }

    @Override
    public List<Cell> getFreeSquares(final int side) {
        return this.getFreeAreas(side, side);
    }

    @Override
    public boolean isFreeArea(final Cell cell, final int width, final int height) {
        if (!this.isFreeCell(cell)) {
            return false;
        }
        Cell c = cell;
        for (int i = 0; i < width; i++) {
            if (!this.isFreeSide(c, Direction.DOWN, height)) {
                return false;
            }
            c = this.getSideCell(c, Direction.RIGHT);
        }
        return true;
    }

    @Override
    public boolean isFreeSide(final Cell cell, final Direction direction, final int length) {

        if (direction.getStepCol() != 0 && length >= this.getCols()) {
            return false;
        }
        if (direction.getStepRow() != 0 && length >= this.getRows()) {
            return false;
        }

        if (!this.isFreeCell(cell)) {
            return false;
        }

        Cell sideCell = this.getSideCell(cell, direction);
        if (this.getOccupiedCells().contains(cell)) {
            return false;
        }
        if (length == 1) {
            return true;
        }
        return this.isFreeSide(sideCell, direction, length - 1);
    }

    @Override
    public boolean isFreeCell(final Cell cell) {
        return this.getEntities().stream().flatMap(e -> e.getCells().stream()).filter(c -> c.equals(cell)).findAny()
                .isEmpty();
    }

    @Override
    public List<Cell> getArea(final Cell cell, final int width, final int height) {
        int w = Math.abs(width);
        int h = Math.abs(height);
        if (w > this.getCols() || h > this.getRows()) {
            throw new IllegalArgumentException();
        }
        return Stream.iterate(cell, c -> this.getSideCell(c, width > 0 ? Direction.RIGHT : Direction.LEFT)).limit(w)
                .flatMap(c -> Stream.iterate(c, r -> this.getSideCell(r, height > 0 ? Direction.DOWN : Direction.UP))
                        .limit(h))
                .collect(Collectors.toList());
    }

}

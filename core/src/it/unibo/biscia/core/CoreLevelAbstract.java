package it.unibo.biscia.core;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * abstract implementation for Board.
 *
 */
abstract class CoreLevelAbstract extends LevelAbstract implements CoreLevel {

    private int level;
    private final List<List<Cell>> cells;
    private Optional<EntitiesObserver> observer = Optional.empty();

    /**
     * basic constructor for empty board.
     * @param cols number of columns 
     * @param rows number of rows
     */
    protected CoreLevelAbstract(final int cols, final int rows) {
        super(cols, rows);
        this.level = 0;
        this.cells = IntStream.range(0, cols)
                .mapToObj(c -> IntStream.range(0, rows)
                        .mapToObj(r -> (Cell) new CellImpl(this, c, r))
                        .collect(Collectors.toList()))
                .collect(Collectors.toList());
    }

    /**
     * basic constructor for empty board.
     * @param cols number of columns 
     * @param rows number of rows
     * @param entities to start 
     */
    protected CoreLevelAbstract(final int cols, final int rows, final List<Entity>  entities) {
        this(cols, rows);
        for (final var e: entities) {
            super.addEntityToSet(e);
        }
    }

    protected final void setObserver(final EntitiesObserver observer) {
        if (this.observer.isPresent()) {
            throw new IllegalStateException();
        }
        this.observer = Optional.of(observer);
    }
    @Override
    public int getCardinal() {
        return level;
    }

    protected final void setLevel(final int level) {
        this.level = level;
    }

    @Override
    public final void addEntity(final Entity entity) {
        super.addEntityToSet(entity);
    }


    @Override
    public String toString() {
        return "Board [level=" + this.level + ", Cols=" + this.getCols() 
        + ", Rows=" + this.getRows() + " Entities=" + this.getEntities() + "]";
    }

    @Override
    public final List<Cell> getCells() {
        return  Collections.unmodifiableList(this.cells.stream()
                .flatMap(l -> l.stream())
                .collect(Collectors.toList()));
    }

    @Override
    public Cell getCell(final int col, final int row) {
        return this.cells.get(col).get(row);
    }

    @Override
    public void performMovements() {
        super.getEntities().stream().filter(e -> e instanceof Movable).forEach(e -> {
            Movable m = (Movable) e;
            if (m.move()) {
                if (this.observer.isPresent()) {
                    this.observer.get().moved(e);
                }
            }
        });
    }

    @Override
    public List<Entity> entitiesOnCells(final List<Cell> cells) {
        return Collections.unmodifiableList(cells.stream().flatMap(c -> this.entitiesOnCell(c).stream()).distinct().collect(Collectors.toList()));
    }

    @Override
    public final List<Entity> entitiesOnCell(final Cell cell) {
        return Collections.unmodifiableList((this.getEntities().stream().filter(e -> e.getCells().contains(cell))).collect(Collectors.toList()));
    }

    @Override
    public final List<Cell> getOccupiedCells() {
        return Collections.unmodifiableList(this.getEntities().stream().flatMap(e -> e.getCells().stream()).distinct().collect(Collectors.toList()));
    }

    @Override
    public final List<Cell> getFreeCells() {
        var occ = this.getOccupiedCells();
        return Collections.unmodifiableList(this.getCells().stream().filter(c -> !(occ.contains(c))).collect(Collectors.toList()));
    }

    @Override
    public final Food getFood() {
        return super.getEntities().stream().filter(e -> e instanceof Food).map(e -> (Food) e).findAny().get();
    }

    @Override
    public final List<Wall> getWalls() {
        return Collections.unmodifiableList(super.getEntities().stream().filter(e -> e instanceof Wall).map(e -> (Wall) e).collect(Collectors.toList()));
    }

    @Override
    public final void removeEntity(final Entity entity) {
        super.removeEntityFromSet(entity);
    }

    @Override
    public final Cell getSideCell(final int col, final int row, final Direction direction) {
        return this.cells.get(super.rotateCol(col + direction.getStepCol())).get(super.rotateRow((row + direction.getStepRow())));
    }

    @Override
    public final Cell getSideCell(final Cell cell, final Direction direction) {
        return this.getSideCell(cell.getCol(), cell.getRow(), direction);
    }
}

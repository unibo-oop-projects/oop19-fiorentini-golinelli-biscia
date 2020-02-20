package it.unibo.biscia.core;

import it.unibo.biscia.core.Level.LevelManaged;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

final class EntityFactoryImpl implements EntityFactory {

    private class Entity implements it.unibo.biscia.core.Entity.EntityManaged {
        private final List<Cell> cells;
        private final EntityType type;

        /**
         * the list of cells (required not empty) do not contains duplicate, else throw
         * IllegalArgumentException.
         * 
         * @param cells list of cell that compose entity
         */
        private Entity(final List<Cell> cells, final EntityType type) {
            this.cells = validateCells(cells);
            this.type = type;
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

        @Override
        public List<Cell> getCells() {
            return Collections.unmodifiableList(this.cells);
        }

        @Override
        public EntityType getType() {
            return this.type;
        }

        @Override
        public LevelManaged getLevel() {
            return EntityFactoryImpl.this.level;
        }

        protected boolean addCell(final Cell cell) {
            if (!this.cells.contains(cell)) {
                this.cells.add(cell);
                return true;
            }
            return false;
        }

        protected void removeCell(final int index) {
            this.cells.remove(index);
        }

    }

    /**
     * extends entity for add movements.
     *
     */
    private class Movable extends EntityFactoryImpl.Entity
            implements it.unibo.biscia.core.Entity.EntityManaged.Movable {
        private Optional<Direction> direction;
        private final int interval;
        private final MovementType movement;
        private int skipped;

        /**
         * 
         * @param entity
         * @param direction
         * @param movementInterval
         */
        private Movable(final it.unibo.biscia.core.Entity entity, final Optional<Direction> direction,
                final int movementInterval, final MovementType movement) {
            super(entity.getCells(), entity.getType());
            this.direction = direction;
            this.interval = movementInterval;
            this.movement = movement;
            this.skipped = 0;
        }

        @Override
        public boolean move() {
            if (!this.direction.isPresent()) {
                return false;
            }
            skipped++;
            if (skipped < this.interval) {
                return false;
            }
            skipped = 0;
            var movRes = this.movement.move(this, this.direction.get());
            List<Cell> newCells = movRes.getCells();
            this.direction = movRes.getDirection();
            if (newCells.size() == this.getCells().size()) {
                boolean changed = false;
                for (int i = 0; i < newCells.size() && !changed; i++) {
                    if (!this.getCells().get(i).equals(newCells.get(i))) {
                        changed = true;
                    }
                }
                if (!changed) {
                    return false;
                }
            }
            super.cells.clear();
            newCells.forEach(c -> super.cells.add(c));
            return true;
        }

        @Override
        public final Optional<Direction> getDirection() {
            return this.direction;
        }

    }

    private class Directable extends EntityFactoryImpl.Movable
            implements it.unibo.biscia.core.Entity.EntityManaged.Movable.Directable {
        private Directable(final it.unibo.biscia.core.Entity entity, final Optional<Direction> direction,
                final int movementInterval, final MovementType movementType) {
            super(entity, direction, movementInterval, movementType);
        }

        @Override
        public void setDirection(final Optional<Direction> direction) {
            // allow direction only if the movement in this direction not crush on second
            // cell of entity.
            if (!super.movement.acceptDirection(this, direction)) {
                return;
            }
            super.direction = direction;
        }
    }

    private final class Snake extends EntityFactoryImpl.Directable
            implements it.unibo.biscia.core.Entity.EntityManaged.Eater,
            it.unibo.biscia.core.Entity.EntityManaged.Movable.Directable,
            it.unibo.biscia.core.Entity.EntityManaged.Trimmable {
        private static final int INITIAL_SIZE = 2;
        private int increaseLength;

        private Snake(final it.unibo.biscia.core.Entity entity, final Optional<Direction> direction,
                final MovementType movementType, final int startEnergy) {
            super(entity, direction, 1, movementType);
            this.increaseLength = startEnergy * INCREMENT_FOR_ENERGY;
            if (this.getCells().size() + this.increaseLength < INITIAL_SIZE) {
                this.increaseLength = INITIAL_SIZE - this.getCells().size();
            }
        }

        @Override
        public List<Cell> getCells() {
            return super.getCells();
        }

        @Override
        public EntityType getType() {
            return EntityType.SNAKE;
        }

        @Override
        public boolean move() {
            Cell cell = this.getCells().get(this.getCells().size() - 1);
            if (!super.move()) {
                return false;
            }
            this.grow(cell);
            return true;
        }

        @Override
        public void eat(final int energy) {
            this.increaseLength = this.increaseLength + energy * INCREMENT_FOR_ENERGY;
        }

        @Override
        public boolean grow(final Cell cell) {
            if (this.increaseLength > 0) {
                if (!this.getCells().contains(cell)) {
                    if (super.addCell(cell)) {
                        this.increaseLength--;
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public void trim(final Cell cell) {
            if (this.getCells().contains(cell)) {
                int i = this.getCells().indexOf(cell);
                while (this.getCells().size() > i) {
                    super.removeCell(i);
                }
            }
        }

    }

    private final class Eatable extends Entity implements it.unibo.biscia.core.Entity.EntityManaged.Eatable {
        private final int energy;

        private Eatable(final Entity entity, final int energy) {
            super(entity.cells, entity.getType());
            this.energy = energy;
        }

        @Override
        public int getEnergy() {
            return this.energy;
        }
    }

    private final Level.LevelManaged level;

    EntityFactoryImpl(final Level.LevelManaged level) {
        this.level = level;
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged.Movable.Directable makeBabySnake(final boolean runEver) {
        return makeAdultSnake(Arrays.asList(this.level.getNewSnakePosition()), 0,
                (runEver ? Optional
                        .of(Direction.values()[Direction.RIGHT.ordinal() + this.level.getDirectables().size()])
                        : Optional.empty()),
                runEver);
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged.Movable.Directable makeAdultSnake(final List<Cell> cells,
            final int energy, final Optional<Direction> direction, final boolean runEver) {
        return new Snake(new Entity(cells, EntityType.SNAKE), direction,
                runEver ? MovementType.SLITHER : MovementType.SLITHER_AND_STOP, 0);
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged.Eatable makeCasualFood(final int energy) {
        List<Cell> cells = this.level.getFreeCells();
        if (cells.isEmpty()) {
            throw new IllegalStateException("no empty space");
        }
        Random random = new Random();
        return new Eatable(new Entity(Arrays.asList(cells.get(random.nextInt(cells.size()))), EntityType.FOOD), energy);
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged makeEdge() {
        return makeWall(
                this.level
                        .getCells().stream().filter(c -> c.getCol() == 0 || c.getCol() == this.level.getCols() - 1
                                || c.getRow() == 0 || c.getRow() == this.level.getRows() - 1)
                        .collect(Collectors.toList()));
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged makeLinearWall(final Cell start, final int length,
            final Direction direction) {
        return makeWall(level.getArea(start, direction.getStepCol() == 0 ? 1 : length,
                direction.getStepRow() == 0 ? 1 : length));
    }

    @Override
    public it.unibo.biscia.core.Entity.EntityManaged makeWall(final List<Cell> cells) {
        return new Entity(cells, EntityType.WALL);
    }

}

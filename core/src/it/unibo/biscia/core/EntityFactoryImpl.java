package it.unibo.biscia.core;

import it.unibo.biscia.core.MovementStrategy.Movement;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

final class EntityFactoryImpl implements EntityFactory {

    private class Entity implements it.unibo.biscia.core.Entity {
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

        protected boolean addCell(final Cell cell) {
            if (!this.cells.contains(cell)) {
                this.cells.add(cell);
                return true;
            }
            return false;
        }

    }

    private final class Eatable extends EntityFactoryImpl.Entity implements it.unibo.biscia.core.Entity.Eatable {
        private final int energy;

        private Eatable(final EntityFactoryImpl.Entity entity, final int energy) {
            super(entity.getCells(), entity.getType());
            this.energy = energy;
        }

        @Override
        public int getEnergy() {
            // TODO Auto-generated method stub
            return 0;
        }
    }

    /**
     * extends entity for add movements.
     *
     */
    private class Movable extends EntityFactoryImpl.Entity implements it.unibo.biscia.core.Entity.Movable {
        private Optional<Direction> direction;
        private final int interval;
        private final Movement movement;
        private int skipped;

        /**
         * 
         * @param entity
         * @param direction
         * @param movementInterval
         */
        private Movable(final it.unibo.biscia.core.Entity entity, final Optional<Direction> direction,
                final int movementInterval, final it.unibo.biscia.core.MovementStrategy.Movement movement) {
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

            List<Cell> newCells = this.movement.move(level, this.getCells(), this.direction.get());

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
            implements it.unibo.biscia.core.Entity.Movable.Directable {
        private Directable(final it.unibo.biscia.core.Entity entity, final Optional<Direction> direction,
                final int movementInterval, final it.unibo.biscia.core.MovementStrategy.Movement movementStrategy) {
            super(entity, direction, movementInterval, movementStrategy);
        }

        @Override
        public void setDirection(final Optional<Direction> direction) {
            // allow direction only if the movement in this direction not crush on second
            // cell of entity.
            if (direction.isPresent()) {
                if (this.getCells().size() > 1) {
                    if (super.movement.equals(Movement.SLITHER)) {
                        Cell newCell = super.movement.move(EntityFactoryImpl.this.level,
                                Arrays.asList(this.getCells().get(0)), direction.get()).get(0);
                        if (newCell.equals(this.getCells().get(1))) {
                            return;
                        }
                    }
                }

            }
            super.direction = direction;
        }
    }

    private class Snake extends EntityFactoryImpl.Entity
            implements it.unibo.biscia.core.Entity.Eater, it.unibo.biscia.core.Entity.Movable.Directable {
        private static final int INITIAL_SIZE = 3;
        private int increaseLength;
        private EntityFactoryImpl.Directable directable;

        private Snake(final EntityFactoryImpl.Directable directable, final int startEnergy) {
            super(directable.getCells(), EntityType.SNAKE);
            this.directable = directable;
            this.increaseLength = startEnergy;
            if (this.getCells().size() + this.increaseLength < INITIAL_SIZE) {
                this.increaseLength = INITIAL_SIZE - this.getCells().size();
            }
        }

        @Override
        public List<Cell> getCells() {
            return directable.getCells();
        }

        @Override
        public EntityType getType() {
            return EntityType.SNAKE;
        }

        @Override
        public boolean move() {
            Cell cell = this.getCells().get(this.getCells().size() - 1);
            if (!this.directable.move()) {
                return false;
            }
            if (this.increaseLength > 0) {
                if (this.directable.addCell(cell)) {
                    this.increaseLength--;
                }
            }
            return true;
        }

        @Override
        public Optional<Direction> getDirection() {
            return this.directable.getDirection();
        }

        @Override
        public void setDirection(final Optional<Direction> direction) {
            this.directable.setDirection(direction);

        }

        @Override
        public void eat(final int energy) {
            this.increaseLength = this.increaseLength + energy;

        }
    }

    private class Food extends Entity implements it.unibo.biscia.core.Entity.Eatable {
        private final int energy;

        private Food(Entity entity, int energy) {
            super(entity.cells, entity.getType());
            this.energy = energy;
        }

        @Override
        public int getEnergy() {
            return this.energy;
        }
    }

    private EntityFactoryImpl.Entity makeFromEntity(final it.unibo.biscia.core.Entity entity) {
        return new EntityFactoryImpl.Entity(entity.getCells(), entity.getType());
    }

    private final Level.CoreLevel level;

    EntityFactoryImpl(final Level.CoreLevel level) {
        this.level = level;
    }

    @Override
    public it.unibo.biscia.core.Entity.Movable.Directable makeBabySnake() {
        return makeAdultSnake(Arrays.asList(this.level.getNewSnakePosition()), 0, Optional.empty());
    }

    @Override
    public it.unibo.biscia.core.Entity.Movable.Directable makeAdultSnake(final List<Cell> cells, final int energy,
            final Optional<Direction> direction) {
        return new Snake(new EntityFactoryImpl.Directable(new EntityFactoryImpl.Entity(cells, EntityType.SNAKE),
                direction, 1, MovementStrategy.Movement.SLITHER), 0);
    }

    @Override
    public it.unibo.biscia.core.Entity.Eatable makeCasualFood(final int energy) {
        List<Cell> cells = this.level.getFreeCells();
        if (cells.isEmpty()) {
            throw new IllegalStateException("no empty space");
        }
        Random random = new Random();
        return new Eatable(new Entity(Arrays.asList(cells.get(random.nextInt(cells.size()))), EntityType.FOOD), energy);
    }

    @Override
    public it.unibo.biscia.core.Entity makeEdge() {
        return makeWall(
                this.level
                        .getCells().stream().filter(c -> c.getCol() == 0 || c.getCol() == this.level.getCols() - 1
                                || c.getRow() == 0 || c.getRow() == this.level.getRows() - 1)
                        .collect(Collectors.toList()));
    }

    @Override
    public it.unibo.biscia.core.Entity makeLinearWall(final Cell start, final int length, final Direction direction) {
        return makeWall(level.getArea(start, direction.getStepCol() == 0 ? 1 : length,
                direction.getStepRow() == 0 ? 1 : length));
    }

    @Override
    public it.unibo.biscia.core.Entity makeWall(final List<Cell> cells) {
        return new Entity(cells, EntityType.WALL);
    }

}

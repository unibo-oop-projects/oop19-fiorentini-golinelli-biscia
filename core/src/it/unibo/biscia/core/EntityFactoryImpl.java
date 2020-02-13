package it.unibo.biscia.core;

import it.unibo.biscia.core.MovementStrategy.Movement;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

final class EntityFactoryImpl implements EntityFactory {

    private class Entity implements it.unibo.biscia.core.Entity {
        private final List<Cell> cells;
        private final EntityType type;

        private Entity(final List<Cell> cells, final EntityType type) {
            this.cells = new LinkedList<>(cells);
            this.type = type;
        }

        @Override
        public List<Cell> getCells() {
            return Collections.unmodifiableList(this.cells);
        }

        @Override
        public EntityType getType() {
            return this.getType();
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
        }

        @Override
        public final boolean move() {
            // TODO Auto-generated method stub
            return false;
        }

        @Override
        public final Optional<Direction> getDirection() {
            return this.direction;
        }

    }

    private final class Directable extends EntityFactoryImpl.Movable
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
                        if (super.movement.move(EntityFactoryImpl.this.level, this.getCells(), super.direction.get())
                                .get(0).equals(this.getCells().get(1))) {
                            return;
                        }
                    }
                }

            }
            super.direction = direction;
        }
    }

    private EntityFactoryImpl.Entity makeFromEntity(final it.unibo.biscia.core.Entity entity) {
        return new EntityFactoryImpl.Entity(entity.getCells(), entity.getType());
    }

    private final Level.LevelManaged level;

    EntityFactoryImpl(final Level.LevelManaged level) {
        this.level = level;
    }

    @Override
    public it.unibo.biscia.core.Entity makeBabySnake() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public it.unibo.biscia.core.Entity makeAdultSnake(final List<Cell> cells) {
        // it.unibo.biscia.core.Entity Auto-generated method stub
        return null;
    }

    @Override
    public it.unibo.biscia.core.Entity makeCasualFood(final int energy) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public it.unibo.biscia.core.Entity makeEdge() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public it.unibo.biscia.core.Entity makeLinearWall(final Cell start, final int length, final Direction direction) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public it.unibo.biscia.core.Entity makeWall(final List<Cell> cells) {
        return new Entity(cells, EntityType.WALL);
    }

}

package it.unibo.biscia.core;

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

    private class Eatable extends EntityFactoryImpl.Entity implements it.unibo.biscia.core.Entity.Eatable {
        private final int energy;

        private Eatable(EntityFactoryImpl.Entity entity, final int energy) {
            super(entity.getCells(), entity.getType());
            this.energy = energy;
        }

        @Override
        public int getEnergy() {
            // TODO Auto-generated method stub
            return 0;
        }
    }

    private class Movable extends EntityFactoryImpl.Entity implements it.unibo.biscia.core.Entity.Movable {
        private Optional<Direction> direction;

        private Movable(final EntityFactoryImpl.Entity entity, Optional<Direction> direction) {
            super(entity.getCells(), entity.getType());
            this.direction = direction;
        }

        @Override
        public boolean move() {
            // TODO Auto-generated method stub
            return false;
        }

        @Override
        public Optional<Direction> getDirection() {
            return this.direction;
        }

    }

    private EntityFactoryImpl.Entity makeFromEntity(final it.unibo.biscia.core.Entity entity) {
        return new EntityFactoryImpl.Entity(entity.getCells(), entity.getType());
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

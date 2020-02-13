package it.unibo.biscia.core;

import java.util.List;

final class EntityFactoryImpl implements EntityFactory {

    @Override
    public Snake makeBabySnake() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Snake makeAdultSnake(final List<Cell> cells) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Food makeCasualFood(final int energy) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Wall makeEdge() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Wall makeLinearWall(final Cell start, int length, final Direction direction) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Wall makeWall(final List<Cell> cells) {
        // TODO Auto-generated method stub
        return null;
    }

}

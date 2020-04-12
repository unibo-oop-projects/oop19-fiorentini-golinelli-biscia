package it.unibo.biscia.core;

import java.util.Map;

interface DirectionHarvester {

    Map<EntityManaged.Movable.Directable, Direction> getCommands();

    void setDirection(EntityManaged.Movable.Directable directable, Direction direction);

}
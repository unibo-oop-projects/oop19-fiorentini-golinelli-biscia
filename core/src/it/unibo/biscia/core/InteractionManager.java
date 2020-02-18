package it.unibo.biscia.core;

import java.util.List;
import java.util.Map;

interface InteractionManager {

    boolean performMovement(Map<Entity, Direction> commands);

    Map<Entity, Entity> getEat();

    List<Entity> getDead();

    List<Entity> getRemoved();

    List<Entity> getUpdated();

}

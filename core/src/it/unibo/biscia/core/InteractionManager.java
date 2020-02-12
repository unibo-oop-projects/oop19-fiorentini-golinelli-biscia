package it.unibo.biscia.core;

import java.util.List;
import java.util.Map;

interface InteractionManager {

    Map<Snake, Food> getEat();

    List<Snake> getDead();

    List<Entity> getRemoved();

    List<Entity> getUpdated();
}

package it.unibo.biscia.core;

interface EntitiesObserver {
    void dead(Snake snake);
    void eat(Snake snake, Food food);
    void moved(Entity entity);
    void removed(Entity entity);
    void added(Entity entity);
}

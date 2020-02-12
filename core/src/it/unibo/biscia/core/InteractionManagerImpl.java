package it.unibo.biscia.core;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

final class InteractionManagerImpl implements InteractionManager {
    private final Map<Snake, Food> eat = new HashMap<>();
    private final List<Snake> dead;
    private final List<Entity> removed = new LinkedList<>();
    private final List<Entity> updated = new LinkedList<>();
    private final CoreLevel coreLevel;
    private final List<Entity> moved;

    InteractionManagerImpl(final CoreLevel coreLevel, final List<Entity> movedEntities) {
        this.coreLevel = coreLevel;
        this.moved = movedEntities;
        List<Snake> snakes = new LinkedList<>(coreLevel.getSnakes());
        // determine snake dead, all snakes intersect other snake or wall

        this.dead = snakes.stream()
                .filter(s -> this.getIntersect((Entity) s).stream()
                        .anyMatch(e -> e.getType().equals(EntityType.BISCIA) || e.getType().equals(EntityType.WALL)))
                .distinct().peek(s -> this.removed.add((Entity) s)).collect(Collectors.toList());
        for (var e : this.dead) {
            snakes.remove(e);
        }
        // determination of food eated snakes not dead intersect food
        snakes.forEach(snake -> {
            Optional<Food> food = this.getIntersect((Entity) snake).stream()
                    .filter(e -> e.getType().equals(EntityType.FOOD)).filter(e -> e instanceof Food).map(f -> (Food) f)
                    .findAny();
            if (food.isPresent()) {
                this.eat.put(snake, food.get());
                this.removed.add((Entity) food.get());
                this.updated.add((Entity) snake);
            }
        });

        this.moved.forEach(m -> {
            if (this.removed.stream().filter(e -> m.equals(e)).findAny().isEmpty()) {
                if (!this.updated.contains(m)) {
                    this.updated.add(m);
                }
            }
        });

    }

    private List<Entity> getIntersect(final Entity entity) {
        List<Entity> ret = new LinkedList<>(entity.getCells().stream()
                .flatMap(c -> this.coreLevel.entitiesOnCell(c).stream().filter(e -> !e.equals(entity)))
                .collect(Collectors.toList()));
        if (entity.getType() == EntityType.BISCIA) {
            if (entity.getCells().stream().distinct().count() < entity.getCells().size()) {
                ret.add(entity);
            }
        }
        return ret;
    }

    @Override
    public Map<Snake, Food> getEat() {
        return this.eat;
    }

    @Override
    public List<Snake> getDead() {
        return this.dead;
    }

    @Override
    public List<Entity> getRemoved() {
        return this.removed;
    }

    @Override
    public List<Entity> getUpdated() {
        return this.updated;
    }

}

package it.unibo.biscia.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

final class InteractionManagerlImpl implements InteractionManager {
    private final Level.LevelManaged coreLevel;
    private final Level.LevelAnalyzer analyzer;
    private final Map<Entity, Integer> eat = new HashMap<>();
    private final Map<Entity, Integer> trimmed = new HashMap<>();
    private final Set<Entity> dead = new HashSet<>();
    private final Set<Entity> removed = new HashSet<>();
    private final Set<Entity> updated = new HashSet<>();

    InteractionManagerlImpl(final Level.LevelManaged coreLevel) {
        this.coreLevel = coreLevel;
        this.analyzer = new LevelAnalyzerImpl(coreLevel);
    }

    private List<Entity> getIntersect(final Entity entity) {
        List<Entity> ret = new LinkedList<>(entity.getCells().stream()
                .flatMap(c -> this.analyzer.entitiesOnCell(c).stream().filter(e -> !e.equals(entity)))
                .collect(Collectors.toList()));
        if (entity.getType() == EntityType.SNAKE) {
            if (entity.getCells().stream().distinct().count() < entity.getCells().size()) {
                ret.add(entity);
            }
        }
        return ret;
    }

    @Override
    public Map<Entity, Integer> getEat() {
        return this.eat;
    }

    @Override
    public Map<Entity, Integer> getTrimmed() {
        return this.trimmed;
    }

    @Override
    public Set<Entity> getRemoved() {
        return this.removed;
    }

    @Override
    public Set<Entity> getUpdated() {
        return this.updated;
    }

    @Override
    public boolean performMovement(final Map<Entity.EntityManaged.Movable.Directable, Direction> commands) {
        this.dead.clear();
        this.eat.clear();
        this.removed.clear();
        this.updated.clear();
        // set direction to directable elements
        commands.forEach((entity, direction) -> {
            if (entity instanceof Entity.EntityManaged.Movable.Directable) {
                ((Entity.EntityManaged.Movable.Directable) entity).setDirection(Optional.of(direction));
            }
        });
        List<Entity.EntityManaged.Movable> moved = new LinkedList<>();
        this.analyzer.getMovables().stream().filter(m -> m.getDirection().isPresent()).filter(m -> m.move())
                .forEach(m -> moved.add(m));
        if (moved.isEmpty()) {
            return false;
        }
        // any eater interset eatable eat his
        this.analyzer.getEater().forEach(eater -> {
            Set<Entity.EntityManaged.Eatable> eateds = new HashSet<>();
            for (var eatable : this.analyzer.getEatables()) {
                for (Cell cell : eatable.getCells()) {
                    if (eater.getCells().contains(cell)) {
                        eateds.add(eatable);
                        eater.eat(eatable.getEnergy());
                    }
                }
            }
            for (var eated : eateds) {
                this.removed.add((Entity) eated);
                this.coreLevel.removeEntity((Entity) eated);
                if (this.eat.containsKey(eater)) {
                    this.eat.put(eater, this.eat.get(eater) + eated.getEnergy());
                } else {
                    this.eat.put(eater, eated.getEnergy());
                }
            }
        });

        // if no intersection no eat or dead
        List<Cell> cellsOfEntities = coreLevel.getEntities().stream().flatMap(e -> e.getCells().stream())
                .collect(Collectors.toList());
        if (cellsOfEntities.size() == cellsOfEntities.stream().distinct().count()) {
            moved.forEach(e -> this.updated.add(e));
            return true;
        }
        List<Entity> directables = new LinkedList<>(this.analyzer.getDirectables());
        // determine snake dead, all snakes intersect other snake or wall
        for (var snake : directables) {
            if (directables.stream().filter(s -> !s.equals(snake))
                    .filter(s -> s.getCells().contains(snake.getCells().get(0))).findAny().isPresent()
                    || this.analyzer.getEntityOfType(EntityType.WALL).stream().filter(s -> !s.equals(snake))
                            .filter(s -> s.getCells().contains(snake.getCells().get(0))).findAny().isPresent()
                    || snake.getCells().stream().skip(1).filter(c -> c.equals(snake.getCells().get(0))).findAny()
                            .isPresent()) {
                this.removed.add(snake);
                this.dead.add(snake);
                this.coreLevel.removeEntity(snake);
            }
        }
        for (var e : this.dead) {
            directables.remove(e);
        }

        moved.forEach(m -> {
            if (this.removed.stream().filter(e -> m.equals(e)).findAny().isEmpty()) {
                if (!this.updated.contains(m)) {
                    this.updated.add(m);
                }
            }
        });
        return true;
    }

}

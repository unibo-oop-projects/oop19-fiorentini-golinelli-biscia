package it.unibo.biscia.core;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

final class ModelImpl implements Model {
    private final Level.LevelManaged coreLevel;
    private final boolean snakeRunAllways;

    private final Map<Entity, Entity> eat = new HashMap<>();
    private final List<Entity> dead = new LinkedList<>();
    private final List<Entity> removed = new LinkedList<>();
    private final List<Entity> updated = new LinkedList<>();

    ModelImpl(final Level.LevelManaged coreLevel, final boolean snakeRunAllways) {
        this.coreLevel = coreLevel;
        this.snakeRunAllways = snakeRunAllways;
    }

    private List<Entity> getIntersect(final Entity entity) {
        List<Entity> ret = new LinkedList<>(entity.getCells().stream()
                .flatMap(c -> this.coreLevel.entitiesOnCell(c).stream().filter(e -> !e.equals(entity)))
                .collect(Collectors.toList()));
        if (entity.getType() == EntityType.SNAKE) {
            if (entity.getCells().stream().distinct().count() < entity.getCells().size()) {
                ret.add(entity);
            }
        }
        return ret;
    }

    @Override
    public Map<Entity, Entity> getEat() {
        return this.eat;
    }

    @Override
    public List<Entity> getDead() {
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

    @Override
    public boolean performMovement(final Map<Entity, Direction> commands) {
        this.dead.clear();
        this.eat.clear();
        this.removed.clear();
        this.updated.clear();
        // set direction to directable elements
        commands.forEach((entity, direction) -> {
            if (entity instanceof Entity.Movable.Directable) {
                ((Entity.Movable.Directable) entity).setDirection(Optional.of(direction));
            }
        });
        List<Entity.Movable> moved = new LinkedList<>();
        this.coreLevel.getMovables().stream().peek(e -> System.out.println("movable " + e))
                .filter(m -> m.getDirection().isPresent())
                .peek(e -> System.out.println("with direction " + e + " " + e.getDirection().get()))
                .filter(m -> m.move()).peek(e -> System.out.println("moved " + e)).forEach(m -> moved.add(m));
        /*
         * if (!this.snakeRunAllways) { moved.stream().filter(m -> m instanceof
         * Entity.Movable.Directable).map(m -> (Entity.Movable.Directable) m) .peek(d ->
         * d.getDirection().isPresent()).forEach(d -> d.setDirection(Optional.empty()));
         * }
         */
        if (moved.isEmpty()) {
            return false;
        }

        // if no intersection no eat or dead
        List<Cell> cellsOfEntities = coreLevel.getEntities().stream().flatMap(e -> e.getCells().stream())
                .collect(Collectors.toList());
        if (cellsOfEntities.size() == cellsOfEntities.stream().distinct().count()) {
            moved.forEach(e -> this.updated.add(e));
            return true;
        }
        List<Entity> snakes = new LinkedList<>(coreLevel.getDirectables());
        // determine snake dead, all snakes intersect other snake or wall
        for (var snake : snakes) {
            if (snakes.stream().filter(s -> !s.equals(snake))
                    .filter(s -> s.getCells().contains(snake.getCells().get(0))).findAny().isPresent()
                    || this.coreLevel.getWalls().stream().filter(s -> !s.equals(snake))
                            .filter(s -> s.getCells().contains(snake.getCells().get(0))).findAny().isPresent()
                    || snake.getCells().stream().skip(1).filter(c -> c.equals(snake.getCells().get(0))).findAny()
                            .isPresent()) {
                this.removed.add(snake);
                this.dead.add(snake);
            }
        }
        for (var e : this.dead) {
            snakes.remove(e);
        }
        // determination of food eated snakes not dead intersect food
        snakes.forEach(snake -> {
            Optional<Entity> food = this.getIntersect(snake).stream().filter(e -> e.getType().equals(EntityType.FOOD))
                    .findAny();
            if (food.isPresent()) {
                this.eat.put(snake, food.get());
                this.removed.add(food.get());
                this.updated.add(snake);
            }
        });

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

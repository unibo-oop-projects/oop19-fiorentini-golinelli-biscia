package it.unibo.biscia.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class InteractionManagerlImpl implements InteractionManager {
    private final Level.LevelManaged coreLevel;
    private final LevelAnalyzer analyzer;
    private final Map<Entity, Integer> eat = new HashMap<>();
    private final Map<Entity, Integer> trimmed = new HashMap<>();
    private final Set<Entity> removed = new HashSet<>();
    private final Set<Entity> updated = new HashSet<>();

    InteractionManagerlImpl(final Level.LevelManaged coreLevel) {
        this.coreLevel = coreLevel;
        this.analyzer = coreLevel.getAnalyzer();
    }

    private Set<Entity> getIntersect(final Entity entity, final Set<Entity> inter) {
        return inter.stream().filter(e -> !e.equals(entity))
                .filter(e -> e.getCells().stream().filter(c -> entity.getCells().contains(c)).findAny().isPresent())
                .collect(Collectors.toSet());
    }

    private Set<Entity> getIntersect(final Entity entity) {
        return getIntersect(entity, this.getEntityIntrecated());
    }

    private Set<Entity> getEntityIntrecated() {
        List<Cell> cellsOfintersect = this.coreLevel.getEntities().stream().flatMap(e -> e.getCells().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting())).entrySet().stream()
                .filter(e -> e.getValue() > 0).map(e -> e.getKey()).collect(Collectors.toList());
        return this.coreLevel.getAnalyzer().entitiesOnCells(cellsOfintersect).stream().collect(Collectors.toSet());
    }

    private int detectEat() {
        int removed = this.removed.size();
        Set<Entity> inter = this.getEntityIntrecated();
        for (int i = 0; i < 4; i++) {
            final int j = i;
            inter.stream().filter(e -> (j > 1) || e instanceof Entity.EntityManaged.Eater)
                    .filter(e -> (j > 0) || e instanceof Entity.EntityManaged.Movable.Directable).forEach(eater -> {
                        this.getIntersect(eater).stream()
                                .filter(eatable -> eatable instanceof Entity.EntityManaged.Eatable).forEach(eatable -> {
                                    this.removed.add(eatable);
                                    this.coreLevel.removeEntity(eatable);
                                    if (eater instanceof Entity.EntityManaged.Eater) {
                                        int energy = ((Entity.EntityManaged.Eatable) eatable).getEnergy();
                                        ((Entity.EntityManaged.Eater) eater).eat(energy);
                                        this.updated.add(eater);
                                        this.eat.put(eater, energy + this.eat.getOrDefault(eater, 0));
                                    }
                                    this.updated.remove(eatable);
                                });
                    });
        }
        return this.removed.size() - removed;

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

    private Set<Entity.EntityManaged.Movable> moveAllMoveable(
            final Map<Entity.EntityManaged.Movable.Directable, Direction> commands) {
        // set direction to directable elements
        commands.forEach((entity, direction) -> {
            if (entity instanceof Entity.EntityManaged.Movable.Directable) {
                ((Entity.EntityManaged.Movable.Directable) entity).setDirection(Optional.of(direction));
            }
        });
        return this.analyzer.getMovables().stream().filter(m -> m.getDirection().isPresent()).filter(m -> m.move())
                .collect(Collectors.toSet());
    }

    @Override
    public boolean performMovement(final Map<Entity.EntityManaged.Movable.Directable, Direction> commands) {
        this.eat.clear();
        this.removed.clear();
        this.updated.clear();
        // muovo i moveable
        moveAllMoveable(commands).forEach(e -> this.updated.add(e));
        if (this.updated.isEmpty()) {
            return false;
        }
        Set<Entity> inter = this.getEntityIntrecated();
        // se non ci sono intersezioni esco con true
        if (inter.isEmpty()) {
            return true;
        }
        // gestisco le mangiate
        if (this.detectEat() > 0) {
            inter = this.getEntityIntrecated();
        }
        // GESTIONE DEI PERSONAGGI COMANDATI
        // a questo punto cerco i directable che intersecano con la testa (se sono
        // SNAKE) o con tutto il corpo (SE NON SONO SNAKE) qualcosa (anche se stessi) e
        // li elimino (tutti insieme, non in ordine, così due che si scontrano di testa
        // muoiono entrambi)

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
                this.updated.remove(snake);
                this.coreLevel.removeEntity(snake);
            }
        }
        return true;
    }

}

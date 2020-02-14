package it.unibo.biscia.core;

import it.unibo.biscia.core.Level.CoreLevel;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * a simple implementation of food.
 * 
 *
 */
final class FoodImpl implements Entity.Eatable {
    private final int value;
    private final Level.CoreLevel coreLevel;
    private final Cell cell;

    FoodImpl(final CoreLevel coreLevel, final int value) {
        this.coreLevel = coreLevel;
        this.value = value;
        var cells = this.coreLevel.getFreeCells();
        Random random = new Random();
        this.cell = cells.get(random.nextInt(cells.size()));
    }

    @Override
    public List<Cell> getCells() {
        return Collections.unmodifiableList(Stream.generate(() -> this.cell).limit(1).collect(Collectors.toList()));
    }

    @Override
    public int getEnergy() {
        return this.value;
    }

    @Override
    public String toString() {
        return String.valueOf(this.value);
    }

    @Override
    public EntityType getType() {
        return EntityType.FOOD;
    }

}

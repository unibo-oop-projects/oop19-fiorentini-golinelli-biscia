package it.unibo.biscia.core;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.Test;

/**
 * testing core function.
 *
 */
public class TestCore {

    /**
     * test for Level.
     */
    @Test
    public void testLevel() {
        final Level.LevelManaged cl = new LevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        final Level l = (Level) cl;
        assertEquals(Level.MIN_COLS, cl.getCols(), "number of cols");
        assertEquals(Level.MIN_ROWS, cl.getRows(), "number of rows");
        assertEquals(l, cl, "Compare class and superclass");
    }

    /**
     * test for entity factory.
     */
    @Test
    public void testEntityFactory() {
        var level = new LevelImpl();
        EntityFactory entityFactory = new EntityFactoryImpl(level);

        int occupies = (level.getCols() + level.getRows() - 2) * 2;
        int entityCount = 1;
        level.addEntity(entityFactory.makeEdge());
        assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after edge");
        assertEquals(level.getCells().size() - occupies, level.getFreeCells().size(),
                "numbers of free cells correct after edge");
        level.addEntity(entityFactory.makeLinearWall(level.getCell(1, 1), 1, Direction.DOWN));
        occupies++;
        entityCount++;
        assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after single wall");
        assertEquals(level.getCells().size() - occupies, level.getFreeCells().size(),
                "numbers of free cells correct after single wall");
        int maxFood = level.getCells().size() - occupies;
        for (int i = 0; i < maxFood; i++) {
            level.addEntity(entityFactory.makeCasualFood(1));
            occupies++;
            entityCount++;
            assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after food");
            assertEquals(level.getCells().size() - occupies, level.getFreeCells().size(),
                    "numbers of free cells correct");
            assertEquals(occupies, level.getOccupiedCells().size(), "numbers of occupied cells correct");
        }
        // now no space, to do error
        try {
            level.addEntity(entityFactory.makeCasualFood(1));
            fail("expected error");
        } catch (Exception e) {
            // ok
        }

        while (level.getEntities().size() > 0) {
            entityCount--;
            int freeCells = level.getFreeCells().size();
            level.removeEntity(level.getEntities().get(0));
            assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after remove");
            assertTrue("cells feee not increased", freeCells < level.getFreeCells().size());
            assertTrue("occupied cell not decreased", occupies > level.getOccupiedCells().size());
            occupies = level.getOccupiedCells().size();
        }
        // full alf level
        for (int i = 0; i < level.getRows() / 2; i++) {
            level.addEntity(entityFactory.makeLinearWall(level.getCell(0, i), level.getCols(), Direction.RIGHT));
        }
        for (int i = 0; i < level.getCells().size() * 10; i++) {
            var e = entityFactory.makeCasualFood(1);
            assertTrue("food out of level", level.getCells().contains(e.getCells().get(0)));
            assertTrue("food not in free cell", level.getFreeCells().contains(e.getCells().get(0)));
            assertTrue("food in occupied cell", !level.getOccupiedCells().contains(e.getCells().get(0)));
        }
    }

}

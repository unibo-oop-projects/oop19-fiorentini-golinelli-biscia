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
        // work compare from type converted from private interface to public interface?
        assertEquals(l, cl, "Compare class and superclass");
        // test for cell relations
        assertEquals(l.getCell(1, 0), l.getSideCell(0, 0, Direction.RIGHT), "Right side");
        assertEquals(l.getCell(0, 1), l.getSideCell(0, 0, Direction.DOWN), "Down side");
        assertEquals(l.getCell(0, 0), l.getSideCell(1, 0, Direction.LEFT), "Left side");
        assertEquals(l.getCell(0, 0), l.getSideCell(0, 1, Direction.UP), "Up fail");
        assertEquals(l.getCell(l.getCols() - 1, 0), l.getSideCell(0, 0, Direction.LEFT), "Left to border side");
        assertEquals(l.getCell(0, l.getRows() - 1), l.getSideCell(0, 0, Direction.UP), "Up to border side");
        assertEquals(l.getCell(0, 0), l.getSideCell(l.getCols() - 1, 0, Direction.RIGHT), "Right to border side");
        assertEquals(l.getCell(0, 0), l.getSideCell(0, l.getRows() - 1, Direction.DOWN), "Down to border side");
        Cell c = l.getCell(0, 0);
        Cell c1 = c;
        for (var d : Direction.values()) {
            c1 = l.getSideCell(c1, d);
        }
        assertEquals(c, c1, "Turn around side");
        for (int i = 0; i < l.getCols(); i++) {
            c1 = l.getSideCell(c1, Direction.LEFT);
        }
        assertEquals(c, c1, "Side all columns");
        for (int i = 0; i < l.getRows(); i++) {
            c1 = l.getSideCell(c1, Direction.DOWN);
        }
        assertEquals(c, c1, "Side all rows");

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
            System.out.println("makeCasualFood " + i);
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
            System.out.println("makeCasualFood over");
            level.addEntity(entityFactory.makeCasualFood(1));
            fail("expected error");
        } catch (Exception e) {
            // ok
        }

        while (level.getEntities().size() > 0) {
            System.out.println("remove entity " + level.getEntities().size());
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
            System.out.println("add linear wall " + i);
            level.addEntity(entityFactory.makeLinearWall(level.getCell(0, i), level.getCols(), Direction.RIGHT));
        }
        // test for casual free empty location
        for (int i = 0; i < 100; i++) {
            System.out.println("Casual food " + i + " " + System.currentTimeMillis());
            var e = entityFactory.makeCasualFood(1);
            assertTrue("food out of level", level.getCells().contains(e.getCells().get(0)));
            assertTrue("food not in free cell", level.getFreeCells().contains(e.getCells().get(0)));
            assertTrue("food in occupied cell", !level.getOccupiedCells().contains(e.getCells().get(0)));
        }
    }

    @Test
    public void testModel() {
    }

    @Test
    public void testPlayer() {
        String name = "prova";
        Player.PlayerManaged pm = new PlayerImpl(name);
        assertEquals(name, pm.getName(), "name");
        assertEquals(Player.INITIAL_LIVES, pm.getLives(), "initial lives");
        pm.dead();
        assertEquals(Player.INITIAL_LIVES - 1, pm.getLives(), "lives after dead");
        assertEquals(Player.POINTS_FOR_DEAD, pm.getPoints(), "points after dead");
        pm.addPoints(Player.POINTS_FOR_FOOD_ENERGY);
        assertEquals(Player.POINTS_FOR_DEAD + Player.POINTS_FOR_FOOD_ENERGY, pm.getPoints(), "points added");

    }

    @Test
    public void testMovementType() {

    }
}

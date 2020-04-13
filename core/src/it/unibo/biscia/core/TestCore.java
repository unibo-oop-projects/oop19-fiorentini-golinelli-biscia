package it.unibo.biscia.core;

/*
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.junit.Test;
*/
/**
 * testing core function.
 *
 */
public class TestCore {

//    private EntityFactory makeEntityFactory() {
//        return new EntityFactoryImpl(new LevelImpl(Level.MIN_COLS, Level.MIN_ROWS));
//    }
//
//    /**
//     * test for Level.
//     */
//    @Test
//    public void testLevelImpl() {
//        final LevelManaged cl = new LevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
//        final Level l = (Level) cl;
//        final var analyzer = cl.getAnalyzer();
//        assertEquals("number of cols", Level.MIN_COLS, cl.getCols());
//        assertEquals("number of rows", Level.MIN_ROWS, cl.getRows());
//        // work compare from type converted from private interface to public interface?
//        assertEquals("Compare class and superclass", l, cl);
//        assertEquals("cell count", cl.getCols() * cl.getRows(), cl.getCells().size());
//        assertEquals("full free cell count", cl.getCols() * cl.getRows(), analyzer.getFreeCells().size());
//        assertEquals("full free cell count", 0, analyzer.getOccupiedCells().size());
//        // test for cell relations
//        assertEquals("Right side", l.getCell(1, 0), l.getSideCell(0, 0, Direction.RIGHT));
//        assertEquals("Right side", l.getCell(0, 1), l.getSideCell(0, 0, Direction.DOWN));
//        assertEquals("Left side", l.getCell(0, 0), l.getSideCell(1, 0, Direction.LEFT));
//        assertEquals("Up fail", l.getCell(0, 0), l.getSideCell(0, 1, Direction.UP));
//        assertEquals("Left to border side", l.getCell(l.getCols() - 1, 0), l.getSideCell(0, 0, Direction.LEFT));
//        assertEquals("Up to border side", l.getCell(0, l.getRows() - 1), l.getSideCell(0, 0, Direction.UP));
//        assertEquals("Right to border side", l.getCell(0, 0), l.getSideCell(l.getCols() - 1, 0, Direction.RIGHT));
//        assertEquals("Down to border side", l.getCell(0, 0), l.getSideCell(0, l.getRows() - 1, Direction.DOWN));
//        final Cell c = l.getCell(0, 0);
//        Cell c1 = c;
//        for (final var d : Direction.values()) {
//            c1 = l.getSideCell(c1, d);
//        }
//        assertEquals("Turn around side", c, c1);
//        for (int i = 0; i < l.getCols(); i++) {
//            c1 = l.getSideCell(c1, Direction.LEFT);
//        }
//        assertEquals("Side all columns", c, c1);
//        for (int i = 0; i < l.getRows(); i++) {
//            c1 = l.getSideCell(c1, Direction.DOWN);
//        }
//        assertEquals("Side all rows", c, c1);
//
//    }
//
//    /**
//     * test on cells.
//     */
//    @Test
//    public void testCellImpl() {
//        final int cols = 1000;
//        final Set<Cell> l = new HashSet<>(cols * cols);
//        for (int c = 0; c < cols; c++) {
//            for (int r = 0; r < cols; r++) {
//                final Cell cell = new CellImpl(c, r);
//                assertTrue("Duplicate cell", l.add(cell));
//                assertEquals("cell.getCol()", c, cell.getCol());
//                assertEquals("cell.getRow()", r, cell.getRow());
//                assertEquals("cell not equals", new CellImpl(c, r), cell);
//                assertEquals("hashcode not equals", new CellImpl(c, r).hashCode(), cell.hashCode());
//            }
//        }
//        assertEquals("size of set", cols * cols, l.size());
//    }
//
//    /**
//     * test for entity factory.
//     */
//    @Test
//    public void testEntityFactoryImpl() {
//        final int cols = 30;
//        final int rows = 20;
//        final var level = new LevelImpl(cols, rows);
//        final var analyzer = level.getAnalyzer();
//        final EntityFactory entityFactory = new EntityFactoryImpl(level);
//
//        int occupies = (level.getCols() + level.getRows() - 2) * 2;
//        int entityCount = 1;
//        level.addEntity(entityFactory.makeEdge());
//        assertEquals("numbers of entity not correct after edge", entityCount, level.getEntities().size());
//        assertEquals("numbers of free cells correct after edge", level.getCells().size() - occupies,
//                analyzer.getFreeCells().size());
//        level.addEntity(entityFactory.makeLinearWall(level.getCell(1, 1), 1, Direction.DOWN));
//        occupies++;
//        entityCount++;
//        assertEquals("numbers of entity not correct after single wall", entityCount, level.getEntities().size());
//        assertEquals("numbers of free cells correct after single wall", level.getCells().size() - occupies,
//                analyzer.getFreeCells().size());
//        final int maxFood = level.getCells().size() - occupies;
//        for (int i = 0; i < maxFood; i++) {
//            System.out.println("makeCasualFood " + i);
//            level.addEntity(entityFactory.makeCasualFood(1));
//            occupies++;
//            entityCount++;
//            assertEquals("numbers of entity not correct after food", entityCount, level.getEntities().size());
//            assertEquals("numbers of free cells correct", level.getCells().size() - occupies,
//                    analyzer.getFreeCells().size());
//            assertEquals("numbers of occupied cells correct", occupies, analyzer.getOccupiedCells().size());
//        }
//        // now no space, to do error
//        try {
//            System.out.println("makeCasualFood over");
//            level.addEntity(entityFactory.makeCasualFood(1));
//            fail("expected error");
//        } catch (IllegalStateException e) {
//            // ok
//            System.out.println(e);
//        }
//
//        while (level.getEntities().size() > 0) {
//            System.out.println("remove entity " + level.getEntities().size());
//            entityCount--;
//            final int freeCells = analyzer.getFreeCells().size();
//            level.removeEntity(level.getEntitiesManaged().get(0));
//            assertEquals("numbers of entity not correct after remove", entityCount, level.getEntities().size());
//            assertTrue("cells feee not increased", freeCells < analyzer.getFreeCells().size());
//            assertTrue("occupied cell not decreased", occupies > analyzer.getOccupiedCells().size());
//            occupies = analyzer.getOccupiedCells().size();
//        }
//        // full alf level
//        for (int i = 0; i < level.getRows() / 2; i++) {
//            System.out.println("add linear wall " + i);
//            level.addEntity(entityFactory.makeLinearWall(level.getCell(0, i), level.getCols(), Direction.RIGHT));
//        }
//        // test for casual free empty location
//        for (int i = 0; i < 100; i++) {
//            System.out.println("Casual food " + i + " " + System.currentTimeMillis());
//            final var e = entityFactory.makeCasualFood(1);
//            assertTrue("food out of level", level.getCells().contains(e.getCells().get(0)));
//            assertTrue("food not in free cell", analyzer.getFreeCells().contains(e.getCells().get(0)));
//            assertFalse("food in occupied cell", analyzer.getOccupiedCells().contains(e.getCells().get(0)));
//        }
//    }
//
//    /**
//     * test on player.
//     */
//    @Test
//    public void testPlayerImpl() {
//
//        final String name = "prova";
//        final PlayerManaged pm = new PlayerImpl(name);
//        assertEquals("name", name, pm.getName());
//
//        pm.setDirectable(this.makeEntityFactory().makeBabySnake(false));
//        assertFalse("Directable null", Objects.isNull(pm.getDirectable()));
//        assertFalse("Entity null", Objects.isNull(pm.getDirectable()));
//        try {
//            pm.setDirectable(this.makeEntityFactory().makeBabySnake(false));
//            fail("new diractabe on directable present");
//        } catch (IllegalStateException e) {
//            // ok
//            System.out.println(e);
//        }
//        assertEquals("initial lives", Player.INITIAL_LIVES, pm.getLives());
//        pm.addPoints(Player.POINTS_FOR_FOOD_ENERGY);
//        assertEquals("points added", Player.POINTS_FOR_FOOD_ENERGY, pm.getPoints());
//        final int points = pm.getPoints();
//        pm.dead();
//        assertTrue("Directable not null", Objects.isNull(pm.getDirectable()));
//        assertTrue("Entity not null", Objects.isNull(pm.getDirectable()));
//        assertEquals("lives after dead", Player.INITIAL_LIVES - 1, pm.getLives());
//        assertEquals("points after dead", Player.POINTS_FOR_DEAD + points, pm.getPoints());
//        try {
//            pm.dead();
//            fail("dead without directable");
//        } catch (IllegalStateException e) {
//            // ok
//            System.out.println(e);
//        }
//        while (pm.getLives() > 0) {
//            pm.setDirectable(this.makeEntityFactory().makeBabySnake(false));
//            pm.dead();
//        }
//        try {
//            pm.setDirectable(this.makeEntityFactory().makeBabySnake(false));
//            fail("new directable without lives");
//        } catch (IllegalStateException e) {
//            // ok
//            System.out.println(e);
//        }
//
//    }
//
//    /**
//     * test for movement.
//     */
//    @Test
//    public void testMovementType() {
//        // TODO
//        MovementType m = it.unibo.biscia.core.MovementType.NONE;
//        // m.acceptDirection(entity, direction)
//        // m.move(entity, direction)
//    }
//
//    /**
//     * test on interaction manager.
//     */
//    @Test
//    public void testInteractionManagerImpl() {
//        // TODO
//    }
//
//    /**
//     * test for Direction.
//     */
//    @Test
//    public void testDirection() {
//        // TODO
//    }
//
//    /**
//     * test for EntityType.
//     */
//    @Test
//    public void testEntityType() {
//        // TODO
//    }
//
//    /**
//     * test for LevelAnalyzer.
//     */
//    @Test
//    public void testLevelAnalyzerImpl() {
//        // TODO
//    }
//
//    /**
//     * test for .
//     */
//    @Test
//    public void testLevelLoaderImpl() {
//        // TODO
//    }
//
//    /**
//     * test for .
//     */
//    @Test
//    public void testControllerImpl() {
//        // TODO
//    }

}

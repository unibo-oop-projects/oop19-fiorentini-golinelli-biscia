package it.unibo.biscia.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import it.unibo.biscia.core.Level.LevelManaged;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
        var analyzer = new LevelAnalyzerImpl(cl);
        assertEquals(Level.MIN_COLS, cl.getCols(), "number of cols");
        assertEquals(Level.MIN_ROWS, cl.getRows(), "number of rows");
        // work compare from type converted from private interface to public interface?
        assertEquals(l, cl, "Compare class and superclass");
        assertEquals(cl.getCols() * cl.getRows(), cl.getCells().size(), "cell count");
        assertEquals(cl.getCols() * cl.getRows(), analyzer.getFreeCells().size(), "full free cell count");
        assertEquals(0, analyzer.getOccupiedCells().size(), "empty occupied cell count");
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
     * test on cells.
     */
    @Test
    public void testCell() {
        final int cols = 1000;
        Set<Cell> l = new HashSet<>(cols * cols);
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < cols; r++) {
                Cell cell = new CellImpl(c, r);
                assertTrue("Duplicate cell", l.add(cell));
                assertEquals(c, cell.getCol(), "cell.getCol()");
                assertEquals(r, cell.getRow(), "cell.getRow()");
                assertEquals(new CellImpl(c, r), cell, "cell not equals");
                assertEquals(new CellImpl(c, r).hashCode(), cell.hashCode(), "hashcode not equals");
            }
        }
        assertEquals(cols * cols, l.size(), "size of set");

    }

    /**
     * test for entity factory.
     */
    @Test
    public void testEntityFactoryAndLevel() {
        final int cols = 30;
        final int rows = 20;
        var level = new LevelImpl(cols, rows);
        var analyzer = new LevelAnalyzerImpl(level);
        EntityFactory entityFactory = new EntityFactoryImpl(level);

        int occupies = (level.getCols() + level.getRows() - 2) * 2;
        int entityCount = 1;
        level.addEntity(entityFactory.makeEdge());
        assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after edge");
        assertEquals(level.getCells().size() - occupies, analyzer.getFreeCells().size(),
                "numbers of free cells correct after edge");
        level.addEntity(entityFactory.makeLinearWall(level.getCell(1, 1), 1, Direction.DOWN));
        occupies++;
        entityCount++;
        assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after single wall");
        assertEquals(level.getCells().size() - occupies, analyzer.getFreeCells().size(),
                "numbers of free cells correct after single wall");
        int maxFood = level.getCells().size() - occupies;
        for (int i = 0; i < maxFood; i++) {
            System.out.println("makeCasualFood " + i);
            level.addEntity(entityFactory.makeCasualFood(1));
            occupies++;
            entityCount++;
            assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after food");
            assertEquals(level.getCells().size() - occupies, analyzer.getFreeCells().size(),
                    "numbers of free cells correct");
            assertEquals(occupies, analyzer.getOccupiedCells().size(), "numbers of occupied cells correct");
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
            int freeCells = analyzer.getFreeCells().size();
            level.removeEntity(level.getEntities().get(0));
            assertEquals(entityCount, level.getEntities().size(), "numbers of entity not correct after remove");
            assertTrue("cells feee not increased", freeCells < analyzer.getFreeCells().size());
            assertTrue("occupied cell not decreased", occupies > analyzer.getOccupiedCells().size());
            occupies = analyzer.getOccupiedCells().size();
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
            assertTrue("food not in free cell", analyzer.getFreeCells().contains(e.getCells().get(0)));
            assertTrue("food in occupied cell", !analyzer.getOccupiedCells().contains(e.getCells().get(0)));
        }
    }

    /**
     * test on interaction manager.
     */
    @Test
    public void testInteractionManager() {
        // test for interaction of elements
        // static mode move snake do not move without command
        // static mode move snake move with command and not move after
        // dynamic mode, any movement move the snakes
        // eat food
        // crash snake on wall (dead)
        // crash snake on his body (dead)
        // crash snake on other snake body (aony one snake dead)
        // crash snake on other snake head (both snake dead)
    }

    /**
     * test on player.
     */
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
        // test new snake not possibile if present
        // test dead remove snake
        // test dead not possible in empty directable
        // test new snake added
    }

    /**
     * test for movement.
     */
    @Test
    public void testMovementType() {
        // NONE no movement, after movement empty
        // translation movement e after movement equals at before, accept any direction
        // SLITHERS movement e after movement equals at before, not accept direction on
        // neck
        // SLITHERS and stop movement e after movement empty, not accept direction on
        // neck
        final int side = 20;
        final int startCoord = 10;
        final int testLength = 3;
        LevelManaged level = new LevelImpl(side, side);
        List<Cell> cells = new EntityFactoryImpl(level)
                .makeLinearWall(new CellImpl(startCoord, startCoord), testLength, Direction.RIGHT).getCells();
        var entity = (Entity.EntityManaged.Movable) new EntityFactoryImpl(level).makeAdultSnake(cells, 0,
                Optional.empty(), false);
        for (var direction : Direction.values()) {
            assertFalse("NONE not accept any direction",
                    MovementType.NONE.acceptDirection(entity, Optional.of(direction)));
            assertTrue("TRANSLATE accept any direction",
                    MovementType.TRANSLATE.acceptDirection(entity, Optional.of(direction)));
            if (level.getSideCell(cells.get(0), direction).equals(cells.get(1))) {
                assertFalse("SLITHER not accept direction of neck",
                        MovementType.SLITHER.acceptDirection(entity, Optional.of(direction)));
                assertFalse("SLITHER_AND_STOP not accept direction of neck",
                        MovementType.SLITHER_AND_STOP.acceptDirection(entity, Optional.of(direction)));
            } else {
                assertTrue("SLITHER accept any direction except neck",
                        MovementType.SLITHER.acceptDirection(entity, Optional.of(direction)));
                assertTrue("SLITHER_AND_STOP accept any direction except neck",
                        MovementType.SLITHER_AND_STOP.acceptDirection(entity, Optional.of(direction)));

            }
            assertEquals(cells, MovementType.NONE.move(entity, direction).getCells(), "NONE not move");
            List<Cell> cellsAfter = MovementType.TRANSLATE.move(entity, direction).getCells();
            assertNotEquals(cells, cellsAfter, "TRANSLATE not move");
            assertEquals(cellsAfter, MovementType.TRANSLATE.move(entity, direction).getCells(), "TRANSLATE move");

            assertNotEquals(cells, MovementType.SLITHER.move(entity, direction).getCells(), "SLITHER move");
            assertEquals(cellsAfter, MovementType.SLITHER_AND_STOP.move(entity, direction).getCells(),
                    "SLITHER_AND_STOP move");

        }

    }
}

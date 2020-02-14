package it.unibo.biscia.core;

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
        final Level.LevelManaged cl = new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        final Level l = (Level) cl;
        assertEquals(Level.MIN_COLS, cl.getCols(), "number of cols");
        assertEquals(Level.MIN_ROWS, cl.getRows(), "number of rows");
        assertEquals(l, cl, "Compare class and superclass");
    }

}

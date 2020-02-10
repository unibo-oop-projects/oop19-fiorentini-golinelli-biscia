package it.unibo.biscia.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.Test;

/**
 * testing core function.
 *
 */
public class TestCore {

    /**
     * test for controller.
     */
    @Test
    public void testController() {
        final Controller controller = new ControllerImpl(Arrays.asList("Biscia"), 0, false);
        System.out.println(controller.getPlayers());
    }

    /**
     * test for Level.
     */
    @Test
    public void testCoreLevel() {
        final CoreLevel cl = new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        final Level l = (Level) cl;
        assertEquals(Level.MIN_COLS, cl.getCols(), "Compare cols");
        assertEquals(Level.MIN_ROWS, cl.getRows(), "Compare rows");
        assertEquals(l.hashCode(), cl.hashCode(), "Compare Haschcode");
        assertEquals(l, cl, "Compare class and superclass");
    }

}

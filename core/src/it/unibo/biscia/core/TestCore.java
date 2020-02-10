package it.unibo.biscia.core;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/**
 * testing core function.
 *
 */
public class TestCore {

    private boolean checkErrors(final Runnable runnable, final List<Throwable> admittedErrors, final String messages) {
        try {
            runnable.run();
            fail("Expected error absent: " + messages);
        } catch (Exception e) {
            // System.out.println(e.getClass());
            for (Throwable error : admittedErrors) {
                // System.out.println(error.getClass());
                if (e.getClass().isAssignableFrom(error.getClass())) {
                    System.out.println(e.getClass() + " isAssignableFrom " + error.getClass());
                    return true;
                }
            }
            fail("Unexpected error: " + e.getClass().getName() + " " + messages);
        }
        return false;
    }

    /**
     * test for controller.
     */
    @Test
    public void testController() {
        // test for initial parameters
        // names null
        checkErrors(() -> new ControllerImpl(null, Controller.Speed.STATIC, false),
                Arrays.asList(new NullPointerException()), "player names null");
        // no names
        checkErrors(() -> new ControllerImpl(Collections.emptyList(), Controller.Speed.STATIC, false),
                Arrays.asList(new InvalidParameterException()), "player names empty");
        // not uniqueness name
        checkErrors(() -> new ControllerImpl(Arrays.asList("Biscia", "Biscia"), Controller.Speed.STATIC, false),
                Arrays.asList(new InvalidParameterException()), "player names uniquenes");
        final List<String> names = Arrays.asList("Biscia", "Serpente", "Vipera");
        final Controller controller = new ControllerImpl(names, Controller.Speed.STATIC, false);
        // test for players
        assertEquals(names.size(), controller.getPlayers().size(), "number of players");
        System.out.println(controller.getPlayers());
        controller.getPlayers().forEach(player -> {
            assertEquals(Player.INITIAL_LIVES, player.getLives(), "initial player lives");
            assertTrue("not find one player",
                    names.stream().filter(name -> name.equals(player.getName())).count() == 1);
            assertEquals(0, player.getPoints(), "initial player points");
            assertEquals(Player.INITIAL_LIVES, player.getLives(), "initial player lives");
        });

    }

    /**
     * test for Level.
     */
    @Test
    public void testLevel() {
        final CoreLevel cl = new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        final Level l = (Level) cl;
        assertEquals(Level.MIN_COLS, cl.getCols(), "number of cols");
        assertEquals(Level.MIN_ROWS, cl.getRows(), "number of rows");
        assertEquals(l, cl, "Compare class and superclass");
    }

}

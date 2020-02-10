package it.unibo.biscia.test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.core.ControllerImpl;
import it.unibo.biscia.core.Entity;
import it.unibo.biscia.core.Level;
import it.unibo.biscia.core.Player;
import it.unibo.biscia.events.StateObserver;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/**
 * gloabl test.
 *
 */
public class TestBiscia {

    /**
     * test if code generate error.
     * 
     * @param runnable operation to test errors
     * @param error    error to expect
     * @param messages detailed message
     */
    public static void checkErrors(final Runnable runnable, final Throwable error, final String messages) {
        try {
            runnable.run();
            fail("Expected error absent: " + messages);
        } catch (Exception e) {
            if (e.getClass().isAssignableFrom(error.getClass())) {
                System.out.println(e.getClass() + " isAssignableFrom " + error.getClass());

            } else {
                fail("Unexpected error: " + e.getClass().getName() + " " + messages);
            }
        }
    }

    /**
     * test for controller.
     */
    @Test
    public void testController() {
        var stateObs = new StateObserver() {

            @Override
            public void updatePlayer(final Player player) {
                System.out.println("updatePlayer " + player);
            }

            @Override
            public void update(final List<Entity> entities) {
                System.out.println("update " + entities);

            }

            @Override
            public void resume() {
                System.out.println("resume");

            }

            @Override
            public void remove(final List<Entity> entities) {
                System.out.println("remove " + entities);
            }

            @Override
            public void pause() {
                System.out.println("pause");

            }

            @Override
            public void newLevel(final Level level) {
                System.out.println("newLevel " + level);
            }

            @Override
            public void gameOver() {
                System.out.println("gameOver");

            }

            @Override
            public void add(final List<Entity> entities) {
                System.out.println("add " + entities);
            }
        };
        // test for initial parameters
        // names null
        checkErrors(() -> new ControllerImpl(null, Controller.Speed.STATIC, false), new NullPointerException(),
                "player names null");
        // no names
        checkErrors(() -> new ControllerImpl(Collections.emptyList(), Controller.Speed.STATIC, false),
                new InvalidParameterException(), "player names empty");
        // not uniqueness name
        checkErrors(() -> new ControllerImpl(Arrays.asList("Biscia", "Biscia"), Controller.Speed.STATIC, false),
                new InvalidParameterException(), "player names uniquenes");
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
        controller.attachStateObserver(stateObs);
        // controller.start();
    }
}

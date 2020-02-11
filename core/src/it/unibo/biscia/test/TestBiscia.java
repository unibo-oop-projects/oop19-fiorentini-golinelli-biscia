package it.unibo.biscia.test;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unibo.biscia.core.Controller;
import it.unibo.biscia.core.ControllerImpl;
import it.unibo.biscia.core.Direction;
import it.unibo.biscia.core.Entity;
import it.unibo.biscia.core.Level;
import it.unibo.biscia.core.Player;
import it.unibo.biscia.events.StateObserver;

import java.security.InvalidParameterException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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

        try {
            List<Player> players;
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
            players = controller.getPlayers();
            System.out.println(players);
            assertEquals(names.size(), players.size(), "number of players");
            players.forEach(player -> {
                assertEquals(Player.INITIAL_LIVES, player.getLives(), "initial player lives");
                assertTrue("not find one player",
                        names.stream().filter(name -> name.equals(player.getName())).count() == 1);
                assertEquals(0, player.getPoints(), "initial player points");
                assertEquals(Player.INITIAL_LIVES, player.getLives(), "initial player lives");
            });

            var stateObs = new StateObserver() {
                private boolean pause = true;
                private Level level;
                private boolean gameover;

                @Override
                public void updatePlayer(final Player player) {
                    System.out.println("test updatePlayer " + player + " players=" + players);
                }

                @Override
                public void update(final List<Entity> entities) {
                    System.out.println("test update " + entities + " Level=" + this.level);
                    assertTrue("update entity in pause", !this.pause);
                }

                @Override
                public void resume() {
                    System.out.println("test resume");
                    assertTrue("resume not in pause", !this.pause);
                    this.pause = false;
                    controller.pauseAndResume();
                }

                @Override
                public void remove(final List<Entity> entities) {
                    System.out.println("test remove " + entities + " Level=" + this.level);
                    assertTrue("remove entity in pause", !this.pause);
                }

                @Override
                public void pause() {
                    System.out.println("test pause");
                    assertTrue("pause in pause", this.pause);
                    this.pause = true;
                    if (!Objects.isNull(this.level)) {
                        controller.pauseAndResume();
                    }

                }

                @Override
                public void newLevel(final Level level) {
                    System.out.println("test newLevel " + level);
                    assertTrue("new level not in pause", this.pause);
                    this.level = level;
                }

                @Override
                public void gameOver() {
                    System.out.println("test gameOver" + " Level=" + this.level);
                    assertTrue("Game over not in pause", this.pause);
                    this.gameover = true;
                }

                @Override
                public void add(final List<Entity> entities) {
                    System.out.println("test add " + entities + " Level=" + this.level);
                    assertTrue("add entity in pause", !this.pause);
                }
            };
            controller.attachStateObserver(stateObs);
            Thread wait = new Thread() {
                @Override
                public void run() {
                    System.out.println("wait start");
                    try {
                        sleep(5000);
                        System.out.println("wait end");
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    System.out.println("wait end");
                    controller.end();
                }
            };
            controller.start();
            assertTrue("start not in pause", stateObs.pause);
            controller.pauseAndResume();
            assertTrue("Resume fail", !stateObs.pause);
            wait.start();
            controller.pauseAndResume();
            assertTrue("Pause fail", stateObs.pause);
            controller.move(players.get(0), Direction.UP);
            controller.move(players.get(1), Direction.DOWN);
        } catch (Exception e) {
            e.printStackTrace();
            fail(e.toString());
        }
    }
}

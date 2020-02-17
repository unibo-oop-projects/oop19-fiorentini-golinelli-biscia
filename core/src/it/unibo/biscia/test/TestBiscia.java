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
import java.util.Random;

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
            checkErrors(() -> new ControllerImpl(null, 0, false), new NullPointerException(), "player names null");
            // no names
            checkErrors(() -> new ControllerImpl(Collections.emptyList(), 0, false), new InvalidParameterException(),
                    "player names empty");
            // not uniqueness name
            checkErrors(() -> new ControllerImpl(Arrays.asList("Biscia", "Biscia"), 0, false),
                    new InvalidParameterException(), "player names uniquenes");
            final List<String> names = Arrays.asList("Biscia", "Serpente", "Vipera");
            final Controller controller = // new ControllerDebug(
                    new ControllerImpl(names, 0, false
                    // )
                    );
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
                private volatile boolean iniziato = false;
                private volatile boolean pause = true;
                private Level level;

                public boolean getPause() {
                    return this.pause;
                }

                public boolean getIniziato() {
                    return this.iniziato;
                }

                @Override
                public void update(final List<Entity> entities) {
                    System.out.println("test update " + entities + " Level=" + this.level);
                    assertTrue("update entity in pause", !this.pause);
                }

                @Override
                public void resume() {
                    System.out.println("test resume");
                    assertTrue("resume not started", this.iniziato);
                    assertTrue("resume not in pause", this.pause);
                    this.pause = false;
                }

                @Override
                public void remove(final List<Entity> entities) {
                    System.out.println("test remove " + entities + " Level=" + this.level);
                    assertTrue("remove entity in pause", !this.pause);
                }

                @Override
                public void pause() {
                    System.out.println("test pause");
                    if (this.iniziato) {
                        assertTrue("pause in pause", !this.pause);
                    }
                    this.pause = true;
                }

                @Override
                public void newLevel(final Level level) {
                    System.out.println("test newLevel " + level);
                    this.iniziato = true;
                    assertTrue("new level not in pause", this.pause);
                    this.level = level;
                }

                @Override
                public void gameOver() {
                    System.out.println("test gameOver" + " Level=" + this.level);
                    assertTrue("Game over not in pause", this.pause);
                    // this.gameover = true;
                }

                @Override
                public void add(final List<Entity> entities) {
                    System.out.println("test add " + entities + " Level=" + this.level);
                    assertTrue("add entity in pause", !this.pause);
                }

                @Override
                public void updatePlayer(final Player player) {
                    System.out.println("test updatePlayer " + player + " players=" + players);
                }
            };
            controller.attachStateObserver(stateObs);
            Thread wait = new Thread() {
                private static final int SLEEP_TIME = 2000;
                private static final int LOOP_NUMBER = 3;

                @Override
                public void run() {
                    System.out.println("wait start");
                    Random random = new Random();
                    try {
                        for (int i = 0; i < LOOP_NUMBER; i++) {
                            sleep(SLEEP_TIME);
                            controller.move(players.get(random.nextInt(players.size())),
                                    Direction.values()[random.nextInt(Direction.values().length)]);
                        }
                    } catch (InterruptedException e) { // TODO Auto-generated catch block
                        e.printStackTrace();
                    } finally {
                        System.out.println("wait end");
                        controller.end();
                    }
                }
            };

            controller.start();
            Thread.sleep(1000);
            assertTrue("start not in pause", stateObs.getPause());
            controller.pauseAndResume();
            Thread.sleep(1000);
            assertTrue("Resume fail", !stateObs.getPause());
            controller.pauseAndResume();
            Thread.sleep(1000);
            assertTrue("Pause fail", stateObs.getPause());
            controller.pauseAndResume();
            Thread.sleep(1000);
            assertTrue("Resume 2 fail", !stateObs.getPause());
            controller.pauseAndResume();
            Thread.sleep(1000);
            assertTrue("Pause 2 fail", stateObs.getPause());
            controller.pauseAndResume();
            Thread.sleep(1000);
            assertTrue("Resume 3 fail", !stateObs.getPause());
            controller.move(players.get(0), Direction.UP);
            Thread.sleep(1000);
            controller.move(players.get(1), Direction.DOWN);
            Thread.sleep(1000);
            wait.start();
            wait.join();
        } catch (Exception e) {
            e.printStackTrace();
            fail(e.toString());
        }
    }
}

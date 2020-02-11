package it.unibo.biscia.core;

import it.unibo.biscia.events.GenericEventSubject;
import it.unibo.biscia.events.GenericEventSubjectImpl;
import it.unibo.biscia.events.StateObserver;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * decorator for Controller with debugging utilities (out on console ecc ecc).
 *
 */
public final class ControllerDebug implements Controller, StateObserver {

    private final Controller controller;
    private final GenericEventSubject<StateObserver> stateSubject = new GenericEventSubjectImpl<>();

    /**
     * Constructor for decorator.
     * 
     * @param controller controller to decorate
     */
    public ControllerDebug(final Controller controller) {
        this.controller = controller;
        controller.attachStateObserver(this);
    }

    private String argToString(final Object... arg) {
        if (arg.length == 0) {
            return "";
        }
        if (arg.length == 1) {
            return arg.toString();
        }
        return "[" + Arrays.toString(arg) + "]";
    }

    private void sopl(final String method, final Runnable run, final Object... arg) {
        System.out.println(method + " before " + this.argToString(arg));
        run.run();
        System.out.println("after " + this.argToString(arg));
    }

    private Object soplGetToController(final String method, final Function<Controller, Object> fun,
            final Object... arg) {
        System.out.println(method + " before " + this.argToString(arg, controller));
        Object ret = fun.apply(this.controller);
        System.out.println("after " + this.argToString(arg) + " return " + this.argToString(ret, controller));
        return ret;
    }

    private void soplNotifyController(final String method, final Consumer<Controller> cons, final Object... arg) {
        System.out.println("notify Controller." + method + " before " + this.argToString(arg, controller));
        cons.accept(this.controller);
        System.out.println("after " + this.argToString(arg, controller));
    }

    private void soplNotifyStateObserver(final String method, final Consumer<StateObserver> cons, final Object... arg) {
        System.out.println("notify StateObserver." + method + " before " + this.argToString(arg));
        this.stateSubject.notify(cons);
        System.out.println("after " + this.argToString(arg));
    }

    @Override
    public void move(final Player player, final Direction direction) {
        soplNotifyController("move", c -> c.move(player, direction), player, direction);
    }

    @Override
    public void pauseAndResume() {
        soplNotifyController("pauseAndResume", c -> c.pauseAndResume());
    }

    @Override
    public void end() {
        soplNotifyController("end", c -> c.end());
    }

    @Override
    public void attachStateObserver(final StateObserver observer) {
        sopl("attachStateObserver", () -> stateSubject.attach(observer), observer);

    }

    @Override
    public void detachStateObserver(final StateObserver observer) {
        sopl("detachStateObserver", () -> stateSubject.detach(observer), observer);

    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Player> getPlayers() {
        return (List<Player>) this.soplGetToController("getPlayers", c -> c.getPlayers());
    }

    @Override
    public void start() {
        soplNotifyController("start", c -> c.start());
    }

    @Override
    public void gameOver() {
        this.soplNotifyStateObserver("gameOver", o -> o.gameOver());
    }

    @Override
    public void pause() {
        this.soplNotifyStateObserver("pause", o -> o.pause());
    }

    @Override
    public void resume() {
        this.soplNotifyStateObserver("resume", o -> o.resume());
    }

    @Override
    public void newLevel(final Level level) {
        this.soplNotifyStateObserver("newLevel", o -> o.newLevel(level), level);

    }

    @Override
    public void update(final List<Entity> entities) {
        this.soplNotifyStateObserver("update", o -> o.update(entities), entities);
    }

    @Override
    public void remove(final List<Entity> entities) {
        this.soplNotifyStateObserver("remove", o -> o.remove(entities), entities);

    }

    @Override
    public void add(final List<Entity> entities) {
        this.soplNotifyStateObserver("add", o -> o.add(entities), entities);

    }

    @Override
    public void updatePlayer(final Player player) {
        this.soplNotifyStateObserver("updatePlayer", o -> o.updatePlayer(player), player);
    }

}

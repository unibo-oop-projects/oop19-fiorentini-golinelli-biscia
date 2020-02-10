package it.unibo.biscia.desktop;

import java.util.Arrays;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import it.unibo.biscia.Biscia;
/**
 * entry point of desktop application.
 *
 */
public class DesktopLauncher {

    /**
     * entry point of desktop application.
     * @param arg arguments from command line
     */
    public void main(final String[] arg) {
        printArg(arg);
        final LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        new LwjglApplication(new Biscia(), config);
    }

    /**
     * only for quiet PMD.
     * @param arg arguments from command line
     */
    public void printArg(final String[] arg) {
        if (arg.length > 0) {
            System.out.println(Arrays.toString(arg));
        }
    }

}

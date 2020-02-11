package it.unibo.biscia.desktop;

import it.unibo.biscia.Biscia;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;

/**
 * entry point of desktop application.
 *
 */
public class DesktopLauncher {

    /**
     * entry point of desktop application.
     * 
     * @param arg arguments from command line
     */
    public static void main(final String[] arg) {
        final LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        new LwjglApplication(new Biscia(), config);
    }
}

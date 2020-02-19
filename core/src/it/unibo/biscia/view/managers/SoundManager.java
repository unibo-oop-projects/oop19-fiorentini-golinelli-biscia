package it.unibo.biscia.view.managers;

/**
 * Utility class for Sound files.
 *
 */
public final class SoundManager {
    /**
     * Sound's paths.
     *
     */
    public enum Sounds {
        /**
         * Sound when snake dies.
         */
        DIE("assets/arcade.ttf"),

        /**
         * Sound when snake eats.
         */
        EAT("assets/arcade.ttf"),

        /**
         * Main theme music.
         */
        MAIN_THEME("assets/arcade.ttf");

        private final String filePath;

        Sounds(final String filePath) {
            this.filePath = filePath;
        }

        public String getPath() {
            return filePath;
        }

        public String getName() {
            return this.name() + ".mp3";
        }
    }

    private SoundManager() {
    }
}

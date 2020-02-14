package it.unibo.biscia.core;

interface LevelFactory {
    Level getFirstLevel();

    Level getLevel(int cardinal);

    Level getNextLevel(Level level);

    Level getFromFile(String filename);
}

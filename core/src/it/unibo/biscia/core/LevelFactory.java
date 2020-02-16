package it.unibo.biscia.core;

interface LevelFactory {

    Level.LevelManaged getFirstLevel();

    Level.LevelManaged getLevel(int cardinal);

    Level.LevelManaged getNextLevel(Level level);
}

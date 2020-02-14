package it.unibo.biscia.core;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

interface LevelFactory {
    Level getFirstLevel();

    Level getLevel(int cardinal);

    Level getNextLevel(Level level);

    Level getFromFile(String filename) throws SAXException, IOException, ParserConfigurationException;
}

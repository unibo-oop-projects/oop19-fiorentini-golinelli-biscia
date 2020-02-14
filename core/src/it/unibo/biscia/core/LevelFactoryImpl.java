package it.unibo.biscia.core;

import java.io.File;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

/**
 * for level generator
 *
 */
class LevelFactoryImpl implements LevelFactory {

    @Override
    public Level getFirstLevel() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Level getLevel(int cardinal) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Level getNextLevel(Level level) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Level getFromFile(String filename) {
        final String SEP = File.separator;
        final String PATH_SEP = File.pathSeparator;
        System.out.println("getFromFile " + ClassLoader.getSystemResource("").getPath());
        System.getProperties().forEach((a, b) -> {
            System.out.println(a + " " + b);
        });
        // https://stackoverflow.com/questions/7704827/java-reading-xml-file
        // URL url = cLoader.getSystemResource("assets" + System.);
        File file = new File(filename);
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder;
        try {
            documentBuilder = documentBuilderFactory.newDocumentBuilder();
            Document document;
            try {
                document = documentBuilder.parse(file);
                String usr = document.getElementsByTagName("user").item(0).getTextContent();
                String pwd = document.getElementsByTagName("password").item(0).getTextContent();
                return new CoreLevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
            } catch (SAXException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        } catch (ParserConfigurationException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
    }

}

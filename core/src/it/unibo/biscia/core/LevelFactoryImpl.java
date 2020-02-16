package it.unibo.biscia.core;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * for level generation.
 *
 */
class LevelFactoryImpl implements LevelFactory {

    private final String levelPath;

    LevelFactoryImpl(final String path) {
        levelPath = path;
        System.out.println(path);
    }

    private Level.LevelManaged getEmptyLevel(final int cardinal) {
        var ret = new LevelImpl(Level.MIN_COLS, Level.MIN_ROWS);
        ret.setCardinal(cardinal);
        return ret;
    }

    @Override
    public Level.LevelManaged getFirstLevel() {
        return getLevel(1);
    }

    @Override
    public Level.LevelManaged getLevel(final int cardinal) {

        String fileName = this.levelPath + "level" + cardinal + ".xml";
        File file = new File(fileName);
        var ret = getEmptyLevel(cardinal);
        var entityFactory = new EntityFactoryImpl(ret);
        if (file.exists() && !file.isDirectory()) {
            if (!populateFromFile(entityFactory, ret, file)) {
                System.out.println("popolamento da file fallito");
                ret = getEmptyLevel(cardinal);
            }
        } else {
            populateCasual(entityFactory, ret);
        }

        return ret;

    }

    @Override
    public Level.LevelManaged getNextLevel(final Level level) {
        return getLevel(level.getCardinal() + 1);
    }

    private void populateCasual(final EntityFactory entityFactory, final Level.LevelManaged level) {

        if (level.getCardinal() == 1) {
            return;
        }
        level.addEntity(entityFactory.makeEdge());
        Random random = new Random();

        while (level.getWalls().size() < level.getCardinal() - 1) {
            int cols;
            int rows;
            cols = level.getWalls().size() + 1;
            rows = 1;
            // if ((level.getWalls().size() % 2) == 1) {
            // rows = cols;
            // cols = 1;
            // }
            var areas = level.getFreeAreas(cols, rows);
            if (areas.isEmpty()) {
                return;
            }
            level.addEntity(entityFactory.makeWall(level.getArea(areas.get(random.nextInt(areas.size())), cols, rows)));
        }

    }

    private boolean populateFromFile(final EntityFactory entityFactory, final Level.LevelManaged level,
            final File file) {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder;
        try {
            documentBuilder = documentBuilderFactory.newDocumentBuilder();
            Document document;
            try {
                document = documentBuilder.parse(file);
                if (!document.getDocumentElement().getNodeName().equals("Level")) {
                    System.out.println("root name inconguenete " + document.getDocumentElement().getNodeName());
                    return false;
                }
                List<Entity> walls;
                walls = this.getWallNodes(entityFactory, level, document);
                if (walls.isEmpty()) {
                    System.out.println("nessu nodo nel file");
                    return false;
                }
                walls.forEach(w -> level.addEntity(w));
            } catch (SAXException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return false;
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return false;
            }

        } catch (ParserConfigurationException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private List<Entity> getWallNodes(final EntityFactory entityFactory, final Level.LevelManaged level,
            final Document document) {
        List<Node> walls = this.getChild(document.getDocumentElement(), "Wall");
        List<Entity> ret = new ArrayList<>(walls.size());
        for (var wall : walls) {
            var cells = this.getCellsNodes(level, wall);
            if (cells.isEmpty()) {
                throw new IllegalArgumentException("no cell on wall");
            }
            ret.add(entityFactory.makeWall(cells));
        }
        return ret;
    }

    private List<Node> getChild(final Node parent, final String name) {
        var nodes = parent.getChildNodes();
        if (nodes.getLength() == 0) {
            throw new IllegalArgumentException("no nodes on " + parent);
        }
        List<Node> ret = new ArrayList<>(nodes.getLength());

        for (int i = 0; i < nodes.getLength(); i++) {
            var node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                if (!node.getNodeName().equals(name)) {

                    throw new IllegalArgumentException(
                            "node name not congruent " + node.getNodeName() + " expected " + name);
                }
                ret.add(node);
            }
        }
        return ret;
    }

    private List<Cell> getCellsNodes(final Level.LevelManaged level, final Node wall) {
        List<Node> cells = this.getChild(wall, "Cell");
        List<Cell> ret = new ArrayList<>(cells.size());
        for (var cell : cells) {
            int col = Integer.valueOf(cell.getAttributes().getNamedItem("col").getTextContent());
            int row = Integer.valueOf(cell.getAttributes().getNamedItem("row").getTextContent());
            ret.add(level.getCell(col, row));
        }
        return ret;

    }

}

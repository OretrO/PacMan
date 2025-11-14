package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

/**
 * Map2 - Labyrinthe en forme de croix avec 4 zones
 */
public class Map2 implements IMapGenerator {
    @Override
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        // Convertir les dimensions de pixels en nombre de cellules
        int cellWidth = width / spriteStore.getSpriteSize();
        int cellHeight = height / spriteStore.getSpriteSize();

        GameMap map = new GameMap(cellHeight, cellWidth);

        for (int y = 0; y < cellHeight; y++) {
            for (int x = 0; x < cellWidth; x++) {
                Cell cell = new Cell(y, x);
                cell.spriteProperty().set(spriteStore.getSprite("path"));
                cell.imageProperty().bind(spriteStore.getSprite("path").imageProperty());
                map.setAt(y, x, cell);
            }
        }

        // Bordures
        for (int x = 0; x < cellWidth; x++) {
            map.getAt(0, x).setWall(new Wall(spriteStore.getSprite("wall")));
            map.getAt(cellHeight - 1, x).setWall(new Wall(spriteStore.getSprite("wall")));
        }
        for (int y = 0; y < cellHeight; y++) {
            map.getAt(y, 0).setWall(new Wall(spriteStore.getSprite("wall")));
            map.getAt(y, cellWidth - 1).setWall(new Wall(spriteStore.getSprite("wall")));
        }

        int midX = cellWidth / 2;
        int midY = cellHeight / 2;

        // Murs verticaux
        for (int y = 1; y < cellHeight - 1; y++) {
            if (y < midY - 2 || y > midY + 2) {
                map.getAt(y, midX).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        // Murs horizontaux
        for (int x = 1; x < cellWidth - 1; x++) {
            if (x < midX - 2 || x > midX + 2) {
                map.getAt(midY, x).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        return map;
    }
}

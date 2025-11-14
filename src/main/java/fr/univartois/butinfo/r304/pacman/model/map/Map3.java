package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

/**
 * Map3 - Labyrinthe complexe avec plusieurs obstacles
 */
public class Map3 implements IMapGenerator {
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

        // Blocs dans les coins
        for (int i = 2; i < 5; i++) {
            for (int j = 2; j < 5; j++) {
                // Coin supérieur gauche
                if (j < cellWidth && i < cellHeight) {
                    map.getAt(i, j).setWall(new Wall(spriteStore.getSprite("wall")));
                }
                // Coin supérieur droit
                if (cellWidth - 1 - j >= 0 && i < cellHeight) {
                    map.getAt(i, cellWidth - 1 - j).setWall(new Wall(spriteStore.getSprite("wall")));
                }
                // Coin inférieur gauche
                if (j < cellWidth && cellHeight - 1 - i >= 0) {
                    map.getAt(cellHeight - 1 - i, j).setWall(new Wall(spriteStore.getSprite("wall")));
                }
                // Coin inférieur droit
                if (cellWidth - 1 - j >= 0 && cellHeight - 1 - i >= 0) {
                    map.getAt(cellHeight - 1 - i, cellWidth - 1 - j).setWall(new Wall(spriteStore.getSprite("wall")));
                }
            }
        }

        // Obstacles centraux
        int midX = cellWidth / 2;
        int midY = cellHeight / 2;

        // Mur horizontal au centre
        for (int x = midX - 4; x <= midX + 4; x++) {
            if (x >= 1 && x < cellWidth - 1) {
                map.getAt(midY - 2, x).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        // Mur vertical au centre
        for (int y = midY - 2; y <= midY + 2; y++) {
            if (y >= 1 && y < cellHeight - 1) {
                map.getAt(y, midX).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        return map;
    }
}

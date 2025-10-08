package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

/**
 * Map3 - Labyrinthe complexe avec plusieurs obstacles
 */
public class Map3 implements IMapGenerator {
    @Override
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        GameMap map = new GameMap(height, width);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = new Cell(y, x);
                cell.spriteProperty().set(spriteStore.getSprite("path"));
                cell.imageProperty().bind(spriteStore.getSprite("path").imageProperty());
                map.setAt(y, x, cell);
            }
        }


        for (int x = 0; x < width; x++) {
            map.getAt(0, x).setWall(new Wall(spriteStore.getSprite("wall")));
            map.getAt(height - 1, x).setWall(new Wall(spriteStore.getSprite("wall")));
        }
        for (int y = 0; y < height; y++) {
            map.getAt(y, 0).setWall(new Wall(spriteStore.getSprite("wall")));
            map.getAt(y, width - 1).setWall(new Wall(spriteStore.getSprite("wall")));
        }


        for (int i = 2; i < 5; i++) {
            for (int j = 2; j < 5; j++) {
                // Coin supérieur gauche
                map.getAt(i, j).setWall(new Wall(spriteStore.getSprite("wall")));
                // Coin supérieur droit
                map.getAt(i, width - 1 - j).setWall(new Wall(spriteStore.getSprite("wall")));
                // Coin inférieur gauche
                map.getAt(height - 1 - i, j).setWall(new Wall(spriteStore.getSprite("wall")));
                // Coin inférieur droit
                map.getAt(height - 1 - i, width - 1 - j).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }


        int midX = width / 2;
        int midY = height / 2;


        for (int x = midX - 4; x <= midX + 4; x++) {
            if (x >= 1 && x < width - 1) {
                map.getAt(midY - 2, x).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        for (int y = midY - 2; y <= midY + 2; y++) {
            if (y >= 1 && y < height - 1) {
                map.getAt(y, midX).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        return map;
    }
}


package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

/**
 * Map2 - Labyrinthe en forme de croix avec 4 zones
 */
public class Map2 implements IMapGenerator {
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

        int midX = width / 2;
        int midY = height / 2;


        for (int y = 1; y < height - 1; y++) {
            if (y < midY - 2 || y > midY + 2) {
                map.getAt(y, midX).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }


        for (int x = 1; x < width - 1; x++) {
            if (x < midX - 2 || x > midX + 2) {
                map.getAt(midY, x).setWall(new Wall(spriteStore.getSprite("wall")));
            }
        }

        return map;
    }
}


package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.model.map.Wall;

public class MapGenerator {
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        GameMap map = new GameMap(width, height);
        // Placer les murs sur le pourtour
        for (int x = 0; x < width; x++) {
            map.setAt(x, 0, new Wall(spriteStore.getSprite("wall")));
            map.setAt(x, height - 1, new Wall(spriteStore.getSprite("wall")));
        }
        for (int y = 0; y < height; y++) {
            map.setAt(0, y, new Wall(spriteStore.getSprite("wall")));
            map.setAt(width - 1, y, new Wall(spriteStore.getSprite("wall")));
        }

        return map;
    }
}
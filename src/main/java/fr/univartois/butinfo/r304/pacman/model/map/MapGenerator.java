package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

public class MapGenerator {
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        GameMap map = new GameMap(width, height);
        // Placer les murs sur le pourtour
        for (int x = 0; x < width; x++) {
            Cell topCell = new Cell(x, 0);
            topCell.setWall(new Wall(spriteStore.getSprite("wall")));
            map.setAt(x, 0, topCell);

            Cell bottomCell = new Cell(x, height - 1);
            bottomCell.setWall(new Wall(spriteStore.getSprite("wall")));
            map.setAt(x, height - 1, bottomCell);
        }
        for (int y = 0; y < height; y++) {
            Cell leftCell = new Cell(0, y);
            leftCell.setWall(new Wall(spriteStore.getSprite("wall")));
            map.setAt(0, y, leftCell);

            Cell rightCell = new Cell(width - 1, y);
            rightCell.setWall(new Wall(spriteStore.getSprite("wall")));
            map.setAt(width - 1, y, rightCell);
        }
        return map;
    }
}
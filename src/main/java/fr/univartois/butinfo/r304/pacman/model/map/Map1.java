package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;


public class Map1 implements IMapGenerator {
    @Override
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        GameMap map = new GameMap(height, width);

        // Créer toutes les cellules avec le sprite "path"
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

        return map;
    }
}
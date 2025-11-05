package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;


public class Map1 implements IMapGenerator {
    @Override
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        // Convertir les dimensions de pixels en nombre de cellules
        int cellWidth = width / spriteStore.getSpriteSize();
        int cellHeight = height / spriteStore.getSpriteSize();

        GameMap map = new GameMap(cellHeight, cellWidth);

        // Créer toutes les cellules avec le sprite "path"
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

        return map;
    }
}
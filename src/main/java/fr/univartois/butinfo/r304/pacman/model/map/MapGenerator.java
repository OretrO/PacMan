package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

public class MapGenerator implements IMapGenerator {
    @Override
    public GameMap generateMap(int width, int height, ISpriteStore spriteStore) {
        GameMap map = new GameMap(height, width);
        
        // D'abord, créer toutes les cellules avec un fond de chemin
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = new Cell(y, x);  // Cell(row, column)
                // Donner un sprite de chemin à toutes les cellules par défaut
                cell.spriteProperty().set(spriteStore.getSprite("path"));
                cell.imageProperty().bind(spriteStore.getSprite("path").imageProperty());
                map.setAt(y, x, cell);  // setAt(row, column, cell)
            }
        }
        
        // Ensuite, placer les murs sur le pourtour
        for (int x = 0; x < width; x++) {
            Cell topCell = map.getAt(0, x);  // Première ligne, colonne x
            topCell.setWall(new Wall(spriteStore.getSprite("wall")));

            Cell bottomCell = map.getAt(height - 1, x);  // Dernière ligne, colonne x
            bottomCell.setWall(new Wall(spriteStore.getSprite("wall")));
        }
        for (int y = 0; y < height; y++) {
            Cell leftCell = map.getAt(y, 0);  // Ligne y, première colonne
            leftCell.setWall(new Wall(spriteStore.getSprite("wall")));

            Cell rightCell = map.getAt(y, width - 1);  // Ligne y, dernière colonne
            rightCell.setWall(new Wall(spriteStore.getSprite("wall")));
        }
        return map;
    }
}
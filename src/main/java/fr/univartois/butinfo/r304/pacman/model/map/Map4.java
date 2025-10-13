package fr.univartois.butinfo.r304.pacman.model.map;

public class Map4 implements IMapGenerator{
    @Override
    public GameMap generateMap(int width, int height, fr.univartois.butinfo.r304.pacman.view.ISpriteStore spriteStore) {
        GameMap map = new GameMap(height, width);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = new Cell(y, x);
                cell.spriteProperty().set(spriteStore.getSprite("path"));
                cell.imageProperty().bind(spriteStore.getSprite("path").imageProperty());
                map.setAt(y, x, cell);

            }
        }
        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < (width * height) / 4; i++) {
            int y = rand.nextInt(height);
            int x = rand.nextInt(width);
            Cell wall = new Cell(y, x);
            wall.spriteProperty().set(spriteStore.getSprite("wall"));
            wall.imageProperty().bind(spriteStore.getSprite("wall").imageProperty());
            map.setAt(y, x, wall);
        }
        return map;
    }
}

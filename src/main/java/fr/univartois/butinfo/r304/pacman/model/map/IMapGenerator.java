package fr.univartois.butinfo.r304.pacman.model.map;

import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;

public interface IMapGenerator {
    GameMap generateMap(int width, int height, ISpriteStore spriteStore);
}

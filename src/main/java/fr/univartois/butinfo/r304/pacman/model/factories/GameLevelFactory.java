package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.List;

/**
 * Interface de la Fabrique Abstraite pour générer les niveaux.
 */
public interface GameLevelFactory {

    /**
     * Crée la carte associée à ce niveau.
     */
    GameMap createMap(int width, int height, ISpriteStore spriteStore);

    /**
     * Crée les fantômes pour ce niveau avec leurs stratégies spécifiques.
     */
    List<Ghost> createGhosts(PacmanGame game);

    /**
     * Place les bonus (PacGums, MegaPacGums, Fruits) sur la carte.
     */
    void createBonuses(PacmanGame game, GameMap map);
}
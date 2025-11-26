package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.List;

/**
 * Interface de la Fabrique Abstraite pour la création des niveaux de Pac-Man.
 * Elle permet de générer une famille d'objets cohérente (Carte + Fantômes + Bonus)
 * sans coupler le jeu aux implémentations concrètes.
 */
public interface GameLevelFactory {

    /**
     * Crée la carte (labyrinthe) pour ce niveau.
     * @param width La largeur du jeu en pixels.
     * @param height La hauteur du jeu en pixels.
     * @param spriteStore Le gestionnaire de sprites.
     * @return La carte générée.
     */
    GameMap createMap(int width, int height, ISpriteStore spriteStore);

    /**
     * Crée la liste des fantômes avec leurs stratégies spécifiques pour ce niveau.
     * @param game L'instance du jeu.
     * @return La liste des fantômes.
     */
    List<Ghost> createGhosts(PacmanGame game);

    /**
     * Place les bonus (PacGums, Fruits...) sur la carte.
     * @param game L'instance du jeu.
     * @param map La carte du niveau courant.
     */
    void createBonuses(PacmanGame game, GameMap map);
}
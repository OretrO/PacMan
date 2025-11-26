package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.List;

/**
 * Interface "Fabrique Abstraite" pour la création des niveaux de Pac-Man.
 * Elle définit maintenant comment générer des bonus aléatoires en cours de jeu.
 */
public interface GameLevelFactory {

    /**
     * Crée la carte (le labyrinthe) pour ce niveau.
     *
     * @param width La largeur du jeu en pixels.
     * @param height La hauteur du jeu en pixels.
     * @param spriteStore Le gestionnaire de sprites.
     * @return La carte générée.
     */
    GameMap createMap(int width, int height, ISpriteStore spriteStore);

    /**
     * Crée la liste des fantômes pour ce niveau.
     *
     * @param game L'instance du jeu.
     * @return La liste des fantômes configurés.
     */
    List<Ghost> createGhosts(PacmanGame game);

    /**
     * Place les bonus initiaux sur la carte (Gommes et Méga-Gommes).
     * C'est ce qui définit les conditions de victoire (manger toutes les gommes).
     *
     * @param game L'instance du jeu.
     * @param map La carte du niveau.
     */
    void createBonuses(PacmanGame game, GameMap map);

    /**
     * Fait apparaître un bonus aléatoire sur la carte.
     * Cette méthode est appelée périodiquement (toutes les 20s) par le jeu.
     * Le type de bonus dépend de la difficulté du niveau.
     *
     * @param game L'instance du jeu.
     */
    void spawnRandomBonus(PacmanGame game);
}
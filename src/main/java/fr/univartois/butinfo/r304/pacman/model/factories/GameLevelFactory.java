package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.List;

/**
 * Interface "Fabrique Abstraite" pour la création des niveaux de Pac-Man.
 * <p>
 * Chaque niveau (Facile, Moyen, Difficile) implémentera cette interface pour fournir
 * sa propre version de la carte, des ennemis et des bonus. Cela permet au jeu
 * de changer d'ambiance et de difficulté sans modifier son code principal.
 * </p>
 */
public interface GameLevelFactory {

    /**
     * Crée la carte (le labyrinthe) spécifique à ce niveau.
     *
     * @param width La largeur de la zone de jeu en pixels.
     * @param height La hauteur de la zone de jeu en pixels.
     * @param spriteStore Le gestionnaire d'images pour les murs.
     * @return La carte du jeu générée.
     */
    GameMap createMap(int width, int height, ISpriteStore spriteStore);

    /**
     * Crée la liste des fantômes pour ce niveau.
     * C'est ici qu'on définit leur nombre, leur couleur et surtout leur stratégie (IA).
     *
     * @param game L'instance du jeu (pour que les fantômes puissent interagir avec).
     * @return La liste des fantômes prêts à être ajoutés.
     */
    List<Ghost> createGhosts(PacmanGame game);

    /**
     * Place les bonus (Pac-Gommes, Super-Gommes, Fruits) sur la carte.
     *
     * @param game L'instance du jeu (pour ajouter les bonus à la liste des objets interactifs).
     * @param map La carte du niveau (pour placer les bonus sur les chemins et pas dans les murs).
     */
    void createBonuses(PacmanGame game, GameMap map);
}
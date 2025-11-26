package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.RandomMovementStrategy;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map1;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique pour le Niveau 1 (Débutant).
 * <ul>
 * <li>Carte : Map1 (Labyrinthe simple).</li>
 * <li>Fantômes : 2 fantômes (Orange et Rose) avec une stratégie totalement aléatoire.</li>
 * <li>Bonus : Uniquement des Pac-Gommes classiques.</li>
 * </ul>
 */
public class Level1Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        // On instancie la carte simple (Map1) que vous avez déjà codée
        return new Map1().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        // On ajoute 2 fantômes "stupides" qui se déplacent au hasard
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, new RandomMovementStrategy()));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite pacGumSprite = spriteStore.getSprite("pacgum");
        int size = spriteStore.getSpriteSize();

        // On parcourt toute la grille pour mettre des gommes partout où il n'y a pas de mur
        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    game.addBonus(new PacGum(game, c * size, r * size, pacGumSprite));
                }
            }
        }
    }
}
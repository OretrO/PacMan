package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map2;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique pour le Niveau 2 (Intermédiaire).
 * <ul>
 * <li>Carte : Map2 (Forme en croix).</li>
 * <li>Fantômes : 3 fantômes. Le Rouge vous chasse activement, le Bleu patrouille.</li>
 * <li>Bonus : Apparition de Mega-Gommes dans les coins pour contre-attaquer.</li>
 * </ul>
 */
public class Level2Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map2().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();

        // Le fantôme ROUGE utilise ChaserStrategy : il fonce sur Pac-Man
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));

        // Le fantôme BLEU utilise PatrolStrategy : il garde une zone
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new PatrolMovementStrategy(game)));

        // Le fantôme ORANGE reste aléatoire pour ajouter du chaos
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));

        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite pacGumSprite = spriteStore.getSprite("pacgum");
        Sprite megaSprite = spriteStore.getSprite("megagum");
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    // Logique simple pour détecter les "coins" de la map
                    boolean isCorner = (r < 3 || r > map.getHeight() - 4) && (c < 3 || c > map.getWidth() - 4);

                    // Si c'est un coin, on met une Mega-Gomme qui rend les fantômes vulnérables
                    if (isCorner) {
                        game.addBonus(new MegaPacGum(game, c * size, r * size, megaSprite));
                    } else {
                        game.addBonus(new PacGum(game, c * size, r * size, pacGumSprite));
                    }
                }
            }
        }
    }
}
package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map2; // Carte en croix
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique pour le Niveau 2.
 * Carte différente, fantômes un peu plus agressifs.
 */
public class Level2Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map2().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        // Niveau 2 : 1 Chasseur, 1 Patrouilleur, 1 Aléatoire
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new PatrolMovementStrategy(game)));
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
                    // Ajout de MegaGums dans les coins
                    boolean isCorner = (r < 3 || r > map.getHeight() - 4) && (c < 3 || c > map.getWidth() - 4);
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
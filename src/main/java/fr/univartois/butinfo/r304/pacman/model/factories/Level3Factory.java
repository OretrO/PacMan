package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map4; // Carte complexe (labyrinthe classique)
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique pour le Niveau 3 (Difficile).
 * Carte complexe, stratégies mixtes et bonus spéciaux.
 */
public class Level3Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map4().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();

        // 1. Chasseur agressif
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));

        // 2. Composite (Imprévisible : Chasseur + Aléatoire)
        CompositeMovementStrategy mixedStrategy = new CompositeMovementStrategy();
        mixedStrategy.addStrategy(new ChaserMovementStrategy(game));
        mixedStrategy.addStrategy(new RandomMovementStrategy());
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, mixedStrategy));

        // 3. Embusqueur
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new AmbusherMovementStrategy(game)));

        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite gumSprite = spriteStore.getSprite("pacgum");
        Sprite fruitSprite = spriteStore.getSprite("bonus/cherries"); // Sprite cerise
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    // Petite chance (2%) d'avoir une cerise bonus
                    if (Math.random() < 0.02) {
                        // On utilise la classe PacGum mais avec le sprite Cerise
                        game.addBonus(new PacGum(game, c * size, r * size, fruitSprite));
                    } else {
                        game.addBonus(new PacGum(game, c * size, r * size, gumSprite));
                    }
                }
            }
        }
    }
}
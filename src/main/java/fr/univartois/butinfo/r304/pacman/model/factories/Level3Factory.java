package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map4;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique pour le Niveau 3 (Difficile).
 * Apparition du Super Bonus Galaxian (Composite).
 */
public class Level3Factory implements GameLevelFactory {

    private static final Random RANDOM = new Random();

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map4().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));

        CompositeMovementStrategy mixedStrategy = new CompositeMovementStrategy();
        mixedStrategy.addStrategy(new ChaserMovementStrategy(game));
        mixedStrategy.addStrategy(new RandomMovementStrategy());
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, mixedStrategy));

        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new AmbusherMovementStrategy(game)));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite gumSprite = spriteStore.getSprite("pacgum");
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    game.addBonus(new PacGum(game, c * size, r * size, gumSprite));
                }
            }
        }
    }

    @Override
    public void spawnRandomBonus(PacmanGame game) {
        ISpriteStore spriteStore = game.getSpriteStore();

        // 20% de chance d'avoir le Galaxian, sinon un bonus rare aléatoire
        if (RANDOM.nextDouble() < 0.20) {
            Sprite galaxianSprite = spriteStore.getSprite("bonus/galaxian");

            // CompositeBonus : Active 3 effets en même temps !
            CompositeBonus superBonus = new CompositeBonus(game, 0, 0, galaxianSprite);

            // 1. Vitesse (Cerise/Fraise logic)
            superBonus.addBonus(new SpeedBonus(game, 0, 0, null));
            // 2. Invincibilité (Cloche logic)
            superBonus.addBonus(new InvincibilityBonus(game, 0, 0, null));
            // 3. Ralentissement (Orange logic)
            superBonus.addBonus(new SlowGhostsBonus(game, 0, 0, null));

            game.spawnAnimated(superBonus);
        } else {
            // Sinon spawn un bonus de niveau 2 (Clé, Pomme ou Melon)
            new Level2Factory().spawnRandomBonus(game);
        }
    }
}
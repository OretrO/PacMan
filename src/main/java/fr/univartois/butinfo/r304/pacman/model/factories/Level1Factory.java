package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map1;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique pour le Niveau 1 (Simple).
 * Les bonus aléatoires (toutes les 20s) sont :
 * - Cerises (Vitesse)
 * - Fraise (Ralentir fantômes)
 * - Orange (Points x2)
 * - Cloche (Invincibilité)
 */
public class Level1Factory implements GameLevelFactory {

    private static final Random RANDOM = new Random();

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map1().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, new RandomMovementStrategy()));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        // Bonus fixes : uniquement des PacGums pour le niveau 1
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite pacGumSprite = spriteStore.getSprite("pacgum");
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    game.addBonus(new PacGum(game, c * size, r * size, pacGumSprite));
                }
            }
        }
    }

    @Override
    public void spawnRandomBonus(PacmanGame game) {
        ISpriteStore spriteStore = game.getSpriteStore();
        double chance = RANDOM.nextDouble();

        // Spawn aléatoire des bonus simples
        if (chance < 0.25) {
            // Cerises : Vitesse +50%
            Sprite sprite = spriteStore.getSprite("bonus/cherries");
            game.spawnAnimated(new SpeedBonus(game, 0, 0, sprite));
        } else if (chance < 0.50) {
            // Fraise : Ralenti les fantômes
            Sprite sprite = spriteStore.getSprite("bonus/strawberry");
            game.spawnAnimated(new SlowGhostsBonus(game, 0, 0, sprite));
        } else if (chance < 0.75) {
            // Orange : Points x2
            Sprite sprite = spriteStore.getSprite("bonus/orange");
            game.spawnAnimated(new ScoreMultiplierBonus(game, 0, 0, sprite));
        } else {
            // Cloche : Invincibilité
            Sprite sprite = spriteStore.getSprite("bonus/bell");
            game.spawnAnimated(new InvincibilityBonus(game, 0, 0, sprite));
        }
    }
}
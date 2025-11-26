package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map2;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique pour le Niveau 2 (Moyen).
 * Les bonus aléatoires sont "rares" :
 * - Pomme (Vitesse améliorée)
 * - Melon (Score amélioré)
 * - Clé (Ouvre une porte)
 */
public class Level2Factory implements GameLevelFactory {

    private static final Random RANDOM = new Random();

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map2().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new PatrolMovementStrategy(game)));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        // Bonus fixes : PacGums + MegaGums dans les coins
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite pacGumSprite = spriteStore.getSprite("pacgum");
        Sprite megaSprite = spriteStore.getSprite("megagum");
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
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

    @Override
    public void spawnRandomBonus(PacmanGame game) {
        ISpriteStore spriteStore = game.getSpriteStore();
        double chance = RANDOM.nextDouble();

        if (chance < 0.33) {
            // Pomme : Vitesse améliorée (On utilise SpeedBonus)
            Sprite sprite = spriteStore.getSprite("bonus/apple");
            game.spawnAnimated(new SpeedBonus(game, 0, 0, sprite));
        } else if (chance < 0.66) {
            // Melon : Score amélioré (On utilise ScoreMultiplierBonus)
            Sprite sprite = spriteStore.getSprite("bonus/melon");
            game.spawnAnimated(new ScoreMultiplierBonus(game, 0, 0, sprite));
        } else {
            // Clé : Ouvre une porte temporaire
            // On cible arbitrairement une porte au centre de la map (Map2)
            int doorX = game.getGameMap().getWidth() / 2;
            int doorY = game.getGameMap().getHeight() / 2 - 2;
            Sprite sprite = spriteStore.getSprite("bonus/key");

            // Note : La position (0,0) sera remplacée par spawnAnimated
            game.spawnAnimated(new DoorBonus(game, 0, 0, sprite, doorX, doorY, false));
        }
    }
}
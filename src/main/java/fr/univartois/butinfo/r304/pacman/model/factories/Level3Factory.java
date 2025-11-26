package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map4;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique pour le Niveau 3 (Expert).
 * <ul>
 * <li>Carte : Map4 (Complexe, inspirée de l'original).</li>
 * <li>Fantômes : 3 fantômes avec IA avancée (Chasseur, Embusqueur, et Composite).</li>
 * <li>Bonus : Quelques gommes sont remplacées aléatoirement par des fruits (Cerises).</li>
 * </ul>
 */
public class Level3Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map4().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();

        // Le Rouge chasse toujours
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));

        // Le Rose est imprévisible : il utilise une stratégie Composite qui mélange chasse et hasard
        CompositeMovementStrategy mixedStrategy = new CompositeMovementStrategy();
        mixedStrategy.addStrategy(new ChaserMovementStrategy(game));
        mixedStrategy.addStrategy(new RandomMovementStrategy());
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, mixedStrategy));

        // Le Bleu tente de vous couper la route (Ambusher)
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new AmbusherMovementStrategy(game)));

        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        ISpriteStore spriteStore = game.getSpriteStore();
        Sprite gumSprite = spriteStore.getSprite("pacgum");
        Sprite fruitSprite = spriteStore.getSprite("bonus/cherries");
        int size = spriteStore.getSpriteSize();

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                if (map.getAt(r, c).getWall() == null) {
                    // 2% de chance qu'une gomme soit une cerise (juste visuel pour l'instant ou plus de points)
                    if (Math.random() < 0.02) {
                        game.addBonus(new PacGum(game, c * size, r * size, fruitSprite));
                    } else {
                        game.addBonus(new PacGum(game, c * size, r * size, gumSprite));
                    }
                }
            }
        }
    }
}
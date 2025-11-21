package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map2;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.ArrayList;
import java.util.List;

public class Level2Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map2().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        // Niveau 2 : Plus agressif
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROUGE, new ChaserMovementStrategy(game)));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.BLEU, new PatrolMovementStrategy(game)));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        // Ajout de bonus spécifiques
    }
}
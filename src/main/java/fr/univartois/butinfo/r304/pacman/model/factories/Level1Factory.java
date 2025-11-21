package fr.univartois.butinfo.r304.pacman.model.factories;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Map1;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import java.util.ArrayList;
import java.util.List;

public class Level1Factory implements GameLevelFactory {

    @Override
    public GameMap createMap(int width, int height, ISpriteStore spriteStore) {
        return new Map1().generateMap(width, height, spriteStore);
    }

    @Override
    public List<Ghost> createGhosts(PacmanGame game) {
        List<Ghost> ghosts = new ArrayList<>();
        // Niveau 1 : Peu de fantômes, comportement aléatoire (facile)
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ORANGE, new RandomMovementStrategy()));
        ghosts.add(new Ghost(game, 0, 0, Ghost.CouleurFantome.ROSE, new RandomMovementStrategy()));
        return ghosts;
    }

    @Override
    public void createBonuses(PacmanGame game, GameMap map) {
        // Logique simplifiée : remplir les cases vides de PacGums de base
        // (Vous pouvez reprendre la logique de addGumsToMap de votre PacmanGame ici)
        // Pour l'exemple, on délègue au jeu ou on réimplémente une version simple ici.
    }
}
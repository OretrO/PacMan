package fr.univartois.butinfo.r304.pacman.model.ghost.state;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.model.ghost.state.IGhostState;

public class InvulnerableState implements IGhostState {

    @Override
    public void onCollisionWithPacMan(Ghost ghost, PacMan pacman) {
        // Comportement original : Pac-Man perd une vie
        pacman.loseLife();
    }

    @Override
    public void onStep(Ghost ghost, long timeDelta) {
        // Ne fait rien, l'état n'est pas temporisé
    }

    @Override
    public void onEnterState(Ghost ghost) {
        // Rétablit la stratégie de mouvement par défaut
        ghost.setMovementStrategy(ghost.getDefaultMovementStrategy());

        // Rétablit le sprite original
        ISpriteStore spriteStore = ghost.getGame().getSpriteStore();
        List<String> ids = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> "ghosts/" + ghost.getCouleur().getFolder() + "/" + i)
                .collect(Collectors.toList());
        Sprite sprite = spriteStore.getSprite(8, ids);
        ghost.setSprite(sprite);
    }
}
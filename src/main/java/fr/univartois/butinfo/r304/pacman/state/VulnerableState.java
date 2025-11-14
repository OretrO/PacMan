package fr.univartois.butinfo.r304.pacman.model.ghost.state;

import java.util.List;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.ghost.movement.FleeStrategy;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

public class VulnerableState implements IGhostState {

    // 10 secondes de vulnérabilité
    private static final long VULNERABLE_DURATION_MS = 10000;
    private long timer = 0;

    @Override
    public void onCollisionWithPacMan(Ghost ghost, PacMan pacman) {
        // Le fantôme est mangé et passe à l'état "Fuyant"
        ghost.getGame().addScore(200); // Ajoute des points
        ghost.setState(new FleeingState());
    }

    @Override
    public void onStep(Ghost ghost, long timeDelta) {
        timer += timeDelta;
        if (timer >= VULNERABLE_DURATION_MS) {
            // Le temps est écoulé, passe à l'état de "fin de vulnérabilité"
            ghost.setState(new EndingVulnerabilityState());
        }
    }

    @Override
    public void onEnterState(Ghost ghost) {
        this.timer = 0;

        // Change la stratégie de mouvement pour fuir
        ghost.setMovementStrategy(new FleeStrategy(ghost.getGame()));

        // Change le sprite pour "hurt" (bleu)
        ISpriteStore spriteStore = ghost.getGame().getSpriteStore();
        Sprite sprite = spriteStore.getSprite(5, List.of("ghosts/hurt/1", "ghosts/hurt/2"));
        ghost.setSprite(sprite);
    }
}
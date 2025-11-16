package fr.univartois.butinfo.r304.pacman.model.ghost.movement;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.GhostMovementStrategy;

/**
 * Stratégie de fuite : le fantôme s'éloigne de Pac-Man.
 */
public class FleeStrategy implements GhostMovementStrategy {

    private final PacmanGame game;

    public FleeStrategy(PacmanGame game) {
        this.game = game;
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        IAnimated pacman = game.getPlayer();
        if (pacman == null) return;

        int deltaX = pacman.getX() - ghost.getX();
        int deltaY = pacman.getY() - ghost.getY();

        // Vitesse de fuite (un peu plus lente)
        double speed = PacmanGame.DEFAULT_SPEED * 0.6;

        // Choisir l'axe opposé
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            ghost.setHorizontalSpeed(deltaX > 0 ? -speed : speed); // Fuir horizontalement
            ghost.setVerticalSpeed(0);
        } else {
            ghost.setVerticalSpeed(deltaY > 0 ? -speed : speed); // Fuir verticalement
            ghost.setHorizontalSpeed(0);
        }
    }
}
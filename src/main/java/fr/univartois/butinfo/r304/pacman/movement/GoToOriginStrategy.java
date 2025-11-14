package fr.univartois.butinfo.r304.pacman.model.ghost.movement;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.GhostMovementStrategy;

/**
 * Stratégie de retour à l'origine (après avoir été mangé).
 */
public class GoToOriginStrategy implements GhostMovementStrategy {

    private final double targetX;
    private final double targetY;

    public GoToOriginStrategy(double targetX, double targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        int deltaX = (int) (targetX - ghost.getX());
        int deltaY = (int) (targetY - ghost.getY());

        // Vitesse de retour (très rapide)
        double speed = PacmanGame.DEFAULT_SPEED * 2.0;

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            ghost.setHorizontalSpeed(deltaX > 0 ? speed : -speed);
            ghost.setVerticalSpeed(0);
        } else {
            ghost.setVerticalSpeed(deltaY > 0 ? speed : -speed);
            ghost.setHorizontalSpeed(0);
        }
    }
}
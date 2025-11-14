package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;

/**
 * Stratégie de déplacement aléatoire pour un fantôme.
 * Reproduit le comportement original.
 */
public class  RandomMovementStrategy implements GhostMovementStrategy {

    @Override
    public void chooseDirection(Ghost ghost) {
        // Choisit aléatoirement entre axe horizontal et vertical
        boolean horizontal = PacmanGame.RANDOM.nextBoolean();
        double speed = PacmanGame.DEFAULT_SPEED * 0.8;
        int sign = PacmanGame.RANDOM.nextBoolean() ? 1 : -1;

        if (horizontal) {
            ghost.setHorizontalSpeed(sign * speed);
            ghost.setVerticalSpeed(0);
        } else {
            ghost.setVerticalSpeed(sign * speed);
            ghost.setHorizontalSpeed(0);
        }
    }
}
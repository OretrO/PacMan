package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;

/**
 * Stratégie de patrouille avec fuite (personnalité Clyde).
 * Le fantôme chasse Pac-Man quand il est loin, mais fuit quand il est trop proche.
 */
public class PatrolMovementStrategy implements GhostMovementStrategy {

    private final PacmanGame game;
    private static final int FLEE_DISTANCE = 128; // Distance de fuite (8 cases)

    public PatrolMovementStrategy(PacmanGame game) {
        this.game = game;
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        IAnimated pacman = game.getPlayer();

        if (pacman == null) {
            return; // Sécurité si le joueur n'existe pas encore
        }

        int ghostX = ghost.getX();
        int ghostY = ghost.getY();
        int pacmanX = pacman.getX();
        int pacmanY = pacman.getY();

        // Calculer la distance avec Pac-Man
        int deltaX = pacmanX - ghostX;
        int deltaY = pacmanY - ghostY;
        double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        double speed = PacmanGame.DEFAULT_SPEED * 0.7;

        if (distance < FLEE_DISTANCE) {
            // Fuir : s'éloigner de Pac-Man
            if (Math.abs(deltaX) > Math.abs(deltaY)) {
                ghost.setHorizontalSpeed(deltaX > 0 ? -speed : speed);
                ghost.setVerticalSpeed(0);
            } else {
                ghost.setVerticalSpeed(deltaY > 0 ? -speed : speed);
                ghost.setHorizontalSpeed(0);
            }
        } else {
            // Chasser : se rapprocher de Pac-Man
            if (Math.abs(deltaX) > Math.abs(deltaY)) {
                ghost.setHorizontalSpeed(deltaX > 0 ? speed : -speed);
                ghost.setVerticalSpeed(0);
            } else {
                ghost.setVerticalSpeed(deltaY > 0 ? speed : -speed);
                ghost.setHorizontalSpeed(0);
            }
        }
    }
}
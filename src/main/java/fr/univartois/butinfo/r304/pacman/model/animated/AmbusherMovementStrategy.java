package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;

/**
 * Stratégie d'embuscade (personnalité Pinky).
 * Le fantôme essaie de se positionner devant Pac-Man pour l'intercepter.
 */
public class AmbusherMovementStrategy implements GhostMovementStrategy {

    private final PacmanGame game;
    private static final int ANTICIPATION_DISTANCE = 64; // 4 cases d'avance

    public AmbusherMovementStrategy(PacmanGame game) {
        this.game = game;
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        IAnimated pacman = game.getPlayer();

        if (pacman == null) {
            return; // Sécurité si le joueur n'existe pas encore
        }

        // Calculer la position anticipée de Pac-Man
        int targetX = pacman.getX();
        int targetY = pacman.getY();

        // Anticiper la direction de Pac-Man
        if (pacman.getHorizontalSpeed() > 0) {
            targetX += ANTICIPATION_DISTANCE;
        } else if (pacman.getHorizontalSpeed() < 0) {
            targetX -= ANTICIPATION_DISTANCE;
        }

        if (pacman.getVerticalSpeed() > 0) {
            targetY += ANTICIPATION_DISTANCE;
        } else if (pacman.getVerticalSpeed() < 0) {
            targetY -= ANTICIPATION_DISTANCE;
        }

        // Se diriger vers la position anticipée
        int ghostX = ghost.getX();
        int ghostY = ghost.getY();

        int deltaX = targetX - ghostX;
        int deltaY = targetY - ghostY;

        double speed = PacmanGame.DEFAULT_SPEED * 0.75;

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            ghost.setHorizontalSpeed(deltaX > 0 ? speed : -speed);
            ghost.setVerticalSpeed(0);
        } else {
            ghost.setVerticalSpeed(deltaY > 0 ? speed : -speed);
            ghost.setHorizontalSpeed(0);
        }
    }
}
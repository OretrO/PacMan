package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;

/**
 * Stratégie de poursuite directe de Pac-Man (personnalité Blinky).
 * Le fantôme se dirige toujours vers la position actuelle de Pac-Man.
 */
public class ChaserMovementStrategy implements GhostMovementStrategy {

    private final PacmanGame game;

    public ChaserMovementStrategy(PacmanGame game) {
        this.game = game;
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        // Récupérer la position du joueur
        int pacmanX = game.getPlayer().getX();
        int pacmanY = game.getPlayer().getY();

        int ghostX = ghost.getX();
        int ghostY = ghost.getY();

        // Calculer la différence de position
        int deltaX = pacmanX - ghostX;
        int deltaY = pacmanY - ghostY;

        double speed = PacmanGame.DEFAULT_SPEED * 0.8;

        // Privilégier l'axe où la distance est la plus grande
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            // Se déplacer horizontalement
            ghost.setHorizontalSpeed(deltaX > 0 ? speed : -speed);
            ghost.setVerticalSpeed(0);
        } else {
            // Se déplacer verticalement
            ghost.setVerticalSpeed(deltaY > 0 ? speed : -speed);
            ghost.setHorizontalSpeed(0);
        }
    }
}
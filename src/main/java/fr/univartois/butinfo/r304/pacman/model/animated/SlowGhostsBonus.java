package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui ralentit temporairement tous les fantômes.
 */
public class SlowGhostsBonus extends Bonus {

    private static final double GHOST_SPEED_MULTIPLIER = 0.5; // 50% plus lents
    private static final long SLOW_GHOSTS_DURATION = 8000; // 8 secondes

    public SlowGhostsBonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        // Ralentir tous les fantômes
        game.getGhosts().forEach(ghost -> {
            double currentHSpeed = ghost.getHorizontalSpeed();
            double currentVSpeed = ghost.getVerticalSpeed();
            ghost.setHorizontalSpeed(currentHSpeed * GHOST_SPEED_MULTIPLIER);
            ghost.setVerticalSpeed(currentVSpeed * GHOST_SPEED_MULTIPLIER);
        });

        // Programmer le retour à la normale
        game.scheduleEffect(() -> {
            game.getGhosts().forEach(ghost -> {
                double currentHSpeed = ghost.getHorizontalSpeed();
                double currentVSpeed = ghost.getVerticalSpeed();
                ghost.setHorizontalSpeed(currentHSpeed / GHOST_SPEED_MULTIPLIER);
                ghost.setVerticalSpeed(currentVSpeed / GHOST_SPEED_MULTIPLIER);
            });
        }, SLOW_GHOSTS_DURATION);

        System.out.println("Slow Ghosts Bonus activé ! Les fantômes sont ralentis pendant " + (SLOW_GHOSTS_DURATION/1000) + "s");
    }
}


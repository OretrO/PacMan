package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui augmente temporairement la vitesse de Pac-Man.
 */
public class SpeedBonus extends Bonus {

    private static final double SPEED_MULTIPLIER = 1.5; // 50% plus rapide
    private static final long SPEED_BONUS_DURATION = 7000; // 7 secondes

    public SpeedBonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        // Sauvegarder les vitesses actuelles
        double currentHSpeed = pacMan.getHorizontalSpeed();
        double currentVSpeed = pacMan.getVerticalSpeed();

        // Appliquer le multiplicateur
        pacMan.setHorizontalSpeed(currentHSpeed * SPEED_MULTIPLIER);
        pacMan.setVerticalSpeed(currentVSpeed * SPEED_MULTIPLIER);

        // Programmer la fin de l'effet
        game.scheduleEffect(() -> {
            // Restaurer les vitesses normales
            double boostedHSpeed = pacMan.getHorizontalSpeed();
            double boostedVSpeed = pacMan.getVerticalSpeed();
            pacMan.setHorizontalSpeed(boostedHSpeed / SPEED_MULTIPLIER);
            pacMan.setVerticalSpeed(boostedVSpeed / SPEED_MULTIPLIER);
        }, SPEED_BONUS_DURATION);

        System.out.println("Speed Bonus activé ! Vitesse x" + SPEED_MULTIPLIER + " pendant " + (SPEED_BONUS_DURATION/1000) + "s");
    }
}
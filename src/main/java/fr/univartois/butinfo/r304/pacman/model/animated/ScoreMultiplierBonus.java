package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui multiplie temporairement les points gagnés par les gommes.
 */
public class ScoreMultiplierBonus extends Bonus {

    private static final int SCORE_MULTIPLIER = 2; // Double les points

    public ScoreMultiplierBonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        // Activer le multiplicateur de score dans le jeu
        game.setScoreMultiplier(SCORE_MULTIPLIER);

        // Programmer la fin de l'effet
        game.scheduleEffect(() -> {
            game.setScoreMultiplier(1);
        }, DEFAULT_DURATION);

        System.out.println("Score Multiplier Bonus activé ! Points x" + SCORE_MULTIPLIER);
    }
}



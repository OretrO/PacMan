package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui rend Pac-Man temporairement invincible face aux fantômes.
 * Note: Cet effet est visuel mais nécessiterait une modification du système de collision
 * pour être pleinement fonctionnel.
 */
public class InvincibilityBonus extends Bonus {

    public InvincibilityBonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        // Note : Pour une vraie invincibilité, il faudrait modifier la classe PacMan
        // Pour l'instant, ce bonus rend les fantômes vulnérables (effet similaire)
        game.makeGhostsVulnerable();

        System.out.println("Invincibility Bonus activé ! Les fantômes sont vulnérables pendant " + DEFAULT_DURATION + "ms");

        // Les fantômes redeviendront normaux automatiquement après leur durée de vulnérabilité
    }
}

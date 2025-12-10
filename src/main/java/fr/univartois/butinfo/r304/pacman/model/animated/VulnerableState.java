package fr.univartois.butinfo.r304.pacman.model.animated;

/**
 * Etat : Pac-Man vulnérable. Les collisions avec des fantômes lui font perdre
 * une vie et déclenchent l'invulnérabilité pour une durée donnée.
 */
public class VulnerableState implements PacManState {

    private final long invulnerabilityDurationMs;

    public VulnerableState() {
        this.invulnerabilityDurationMs = 3000;
    }

    public VulnerableState(long invulnerabilityDurationMs) {
        this.invulnerabilityDurationMs = invulnerabilityDurationMs;
    }

    @Override
    public void onEnter(PacManWithState pacman) {
        pacman.restoreAppearance();
        pacman.setSpeedMultiplier(1.0);
    }

    @Override
    public void onExit(PacManWithState pacman) {
        /*
         * Aucune action nécessaire lors de la sortie de l'état vulnérable.
         */
    }

    @Override
    public void onCollisionWithGhost(PacManWithState pacman, Ghost ghost) {
        pacman.loseLife();
        pacman.setState(new InvulnerableState(invulnerabilityDurationMs));
    }

    @Override
    public void onCollisionWithPacGum(PacManWithState pacman, PacGum pacGum) {
        if (!pacGum.isDestroyed()) {
            pacGum.setDestroyed(true);
            pacman.game.pacGumEaten(pacGum);
        }
    }

    @Override
    public void onStep(PacManWithState pacman, long delta) {
        /*
         * Méthode volontairement vide : l'état vulnérable ne nécessite pas
         * de traitement spécifique à chaque frame. Pac-Man reste dans cet
         * état jusqu'à ce qu'une collision avec un fantôme déclenche la
         * transition vers l'état invulnérable.
         */
    }

    @Override
    public boolean canEatPacGum() {
        return true;
    }
}

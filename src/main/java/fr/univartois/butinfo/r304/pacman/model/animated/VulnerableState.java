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

    }

    @Override
    public boolean canEatPacGum() {
        return true;
    }
}

package fr.univartois.butinfo.r304.pacman.model.animated;

/**
 * Etat : Pac-Man vulnérable. Les collisions avec des fantômes lui font perdre
 * une vie et déclenchent l'invulnérabilité pour une durée donnée.
 */
public class VulnerableState implements PacManState {

    private final long invulnerabilityDurationMs;

    public VulnerableState() {
        this.invulnerabilityDurationMs = 3000; // valeur par défaut
    }

    public VulnerableState(long invulnerabilityDurationMs) {
        this.invulnerabilityDurationMs = invulnerabilityDurationMs;
    }

    @Override
    public void onEnter(PacManWithState pacman) {
        // Restaurer l'apparence normale
        pacman.restoreAppearance();
        pacman.setSpeedMultiplier(1.0);
    }

    @Override
    public void onExit(PacManWithState pacman) {
        // rien
    }

    @Override
    public void onCollisionWithGhost(PacManWithState pacman, Ghost ghost) {
        // Perdre une vie via l'instance réelle
        PacMan real = pacman.getDelegate();
        real.loseLife();
        // Passer en état invulnérable pour la durée souhaitée
        pacman.setState(new InvulnerableState(invulnerabilityDurationMs));
    }

    @Override
    public void onCollisionWithPacGum(PacManWithState pacman, PacGum pacGum) {
        // Peut manger des pac-gommes normalement
        pacman.getDelegate().onCollisionWithPacGum(pacGum);
    }

    @Override
    public void onStep(PacManWithState pacman, long delta) {
        // Aucun comportement temporel spécial
    }

    @Override
    public boolean canEatPacGum() {
        return true;
    }
}

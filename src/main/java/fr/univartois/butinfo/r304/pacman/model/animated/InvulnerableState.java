package fr.univartois.butinfo.r304.pacman.model.animated;

/**
 * Etat : Pac-Man invulnérable. Les collisions avec des fantômes n'ont aucun effet.
 * Pendant cet état, Pac-Man ne peut pas manger de pac-gommes. Après expiration
 * du timer, on revient à l'état vulnérable.
 */
public class InvulnerableState implements PacManState {

    private final long durationMs;
    private final double speedMultiplier;

    public InvulnerableState() {
        this(3000, 1.5);
    }

    public InvulnerableState(long durationMs) {
        this(durationMs, 1.5);
    }

    public InvulnerableState(long durationMs, double speedMultiplier) {
        this.durationMs = durationMs;
        this.speedMultiplier = speedMultiplier;
    }

    @Override
    public void onEnter(PacManWithState pacman) {
        pacman.setSpeedMultiplier(speedMultiplier);
        pacman.setInvulnerabilityTimeLeft(durationMs);
        pacman.applyInvulnerableAppearance();
    }

    @Override
    public void onExit(PacManWithState pacman) {
        pacman.setSpeedMultiplier(1.0);
        pacman.setInvulnerabilityTimeLeft(0);
        pacman.restoreAppearance();
    }

    @Override
    public void onCollisionWithGhost(PacManWithState pacman, Ghost ghost) {
        // Aucun effet pendant l'invulnérabilité
    }

    @Override
    public void onCollisionWithPacGum(PacManWithState pacman, PacGum pacGum) {
        // Ne peut pas manger de pac-gommes pendant l'invulnérabilité
    }

    @Override
    public void onStep(PacManWithState pacman, long delta) {
        long left = pacman.getInvulnerabilityTimeLeft();
        if (left > 0) {
            pacman.setInvulnerabilityTimeLeft(Math.max(0, left - delta));
            if (pacman.getInvulnerabilityTimeLeft() == 0) {
                pacman.setState(new VulnerableState());
            }
        }
    }

    @Override
    public boolean canEatPacGum() {
        return false;
    }
}


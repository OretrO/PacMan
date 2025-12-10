package fr.univartois.butinfo.r304.pacman.model.animated;

/**
 * État invulnérable de Pac-Man (pour le bonus d'invincibilité).
 */
public class InvulnerableState implements PacManState {

    private final long invulnerabilityDurationMs;

    public InvulnerableState() {
        this.invulnerabilityDurationMs = 3000;
    }

    public InvulnerableState(long invulnerabilityDurationMs) {
        this.invulnerabilityDurationMs = invulnerabilityDurationMs;
    }

    @Override
    public void onEnter(PacManWithState pacman) {
        // Changer l'apparence de Pac-Man
        pacman.applyInvulnerableAppearance();
        pacman.setInvulnerabilityTimeLeft(invulnerabilityDurationMs);
    }

    @Override
    public void onExit(PacManWithState pacman) {
        // Restaurer l'apparence normale
        pacman.restoreAppearance();
    }

    @Override
    public void onCollisionWithGhost(PacManWithState pacman, Ghost ghost) {
        // Pac-Man est invincible, il ne perd pas de vie
        System.out.println("Pac-Man est invincible ! Le fantôme ne peut pas le toucher.");
    }

    @Override
    public void onCollisionWithPacGum(PacManWithState pacman, PacGum pacGum) {
        // Pac-Man peut toujours manger les gommes
        if (!pacGum.isDestroyed()) {
            pacGum.setDestroyed(true);
            pacman.game.pacGumEaten(pacGum);
        }
    }

    @Override
    public void onStep(PacManWithState pacman, long delta) {
        // Décrémenter le temps d'invulnérabilité
        long timeLeft = pacman.getInvulnerabilityTimeLeft();
        if (timeLeft > 0) {
            timeLeft -= delta;
            pacman.setInvulnerabilityTimeLeft(timeLeft);

            if (timeLeft <= 0) {
                // Fin de l'invulnérabilité, retour à l'état vulnérable
                pacman.setState(new VulnerableState());
            }
        }
    }

    @Override
    public boolean canEatPacGum() {
        return true;
    }
}

package fr.univartois.butinfo.r304.pacman.model.animated;

/**
 * Interface d'un état de Pac-Man pour le State pattern.
 */
public interface PacManState {
    void onEnter(PacManWithState pacman);
    void onExit(PacManWithState pacman);
    void onCollisionWithGhost(PacManWithState pacman, Ghost ghost);
    void onCollisionWithPacGum(PacManWithState pacman, PacGum pacGum);
    void onStep(PacManWithState pacman, long delta);
    boolean canEatPacGum();
}

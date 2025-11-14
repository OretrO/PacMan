package fr.univartois.butinfo.r304.pacman.model.ghost.state;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;

/**
 * L'interface IGhostState définit le contrat pour les différents états
 * d'un fantôme, selon le patron de conception État.
 */
public interface IGhostState {

    /**
     * Gère la collision entre le fantôme (dans cet état) et Pac-Man.
     *
     * @param ghost Le fantôme concerné.
     * @param pacman Le joueur Pac-Man.
     */
    void onCollisionWithPacMan(Ghost ghost, PacMan pacman);

    /**
     * Met à jour l'état (par exemple, un timer).
     *
     * @param ghost Le fantôme concerné.
     * @param timeDelta Le temps écoulé depuis le dernier pas.
     */
    void onStep(Ghost ghost, long timeDelta);

    /**
     * Méthode appelée lorsque le fantôme entre dans cet état.
     * C'est ici que l'apparence et la stratégie de mouvement sont modifiées.
     *
     * @param ghost Le fantôme concerné.
     */
    void onEnterState(Ghost ghost);
}
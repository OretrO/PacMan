package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;

/**
 * Interface définissant une stratégie de déplacement pour un fantôme.
 */
public interface GhostMovementStrategy {

    /**
     * Détermine la direction du fantôme en modifiant ses vitesses.
     *
     * @param ghost Le fantôme dont on veut modifier la direction
     */
    void chooseDirection(Ghost ghost);
}
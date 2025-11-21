package fr.univartois.butinfo.r304.pacman.model.animated;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implémentation du patron Composite pour les stratégies de mouvement.
 * Cette stratégie contient une liste d'autres stratégies et en choisit une
 * aléatoirement à chaque décision, créant un comportement complexe et imprévisible.
 */
public class CompositeMovementStrategy implements GhostMovementStrategy {

    private final List<GhostMovementStrategy> strategies = new ArrayList<>();
    private final Random random = new Random();

    /**
     * Ajoute une sous-stratégie à ce composite.
     * @param strategy La stratégie à ajouter.
     */
    public void addStrategy(GhostMovementStrategy strategy) {
        strategies.add(strategy);
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        if (strategies.isEmpty()) return;

        // Choix aléatoire d'une stratégie parmi celles disponibles
        int index = random.nextInt(strategies.size());
        strategies.get(index).chooseDirection(ghost);
    }
}
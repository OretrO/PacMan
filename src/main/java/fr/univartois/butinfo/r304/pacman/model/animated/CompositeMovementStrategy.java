package fr.univartois.butinfo.r304.pacman.model.animated;

import java.util.ArrayList;
import java.util.List;

/**
 * Une stratégie composite qui contient plusieurs stratégies.
 * Ici, pour l'exemple, on peut imaginer qu'elle applique les stratégies tour à tour
 * ou choisit la première qui donne une direction valide.
 * Pour un comportement plus pertinent dans PacMan, on peut faire une stratégie
 * "Alternante" ou "Pondérée".
 */
public class CompositeMovementStrategy implements GhostMovementStrategy {

    private final List<GhostMovementStrategy> strategies = new ArrayList<>();

    public void addStrategy(GhostMovementStrategy strategy) {
        strategies.add(strategy);
    }

    @Override
    public void chooseDirection(Ghost ghost) {
        // Exemple simple : On alterne les stratégies selon le temps ou une condition.
        // Ici, supposons qu'on utilise la première stratégie disponible dans la liste.
        // Pour un vrai Composite comportemental, on pourrait vérifier une condition
        // pour savoir quelle sous-stratégie activer.

        // Exemple : Si le fantôme est "en haut" de la carte, utiliser stratégie 1, sinon stratégie 2.
        if (!strategies.isEmpty()) {
            // Pour l'illustration : on prend la première.
            // Dans un vrai cas "complexe", on pourrait mixer les vecteurs de déplacement.
            strategies.get(0).chooseDirection(ghost);
        }
    }
}
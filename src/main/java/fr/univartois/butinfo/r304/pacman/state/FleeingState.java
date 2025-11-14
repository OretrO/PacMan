package fr.univartois.butinfo.r304.pacman.model.ghost.state;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.ghost.movement.GoToOriginStrategy;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

public class FleeingState implements fr.univartois.butinfo.r304.pacman.model.ghost.state.IGhostState {

    @Override
    public void onCollisionWithPacMan(Ghost ghost, PacMan pacman) {
        // Ne fait rien, Pac-Man ne peut pas manger un fantôme déjà mangé
    }

    @Override
    public void onStep(Ghost ghost, long timeDelta) {
        // --- MODIFICATION ICI ---
        // On utilise le VRAI point d'origine du fantôme
        double originX = ghost.getOriginX();
        double originY = ghost.getOriginY();

        double dist = Math.hypot(ghost.getX() - originX, ghost.getY() - originY);

        // Si assez proche, redevient invulnérable
        if (dist < ghost.getGame().getSpriteStore().getSpriteSize()) {
            ghost.setState(new fr.univartois.butinfo.r304.pacman.model.ghost.state.InvulnerableState());
        }
        // --- FIN MODIFICATION ---
    }

    @Override
    public void onEnterState(Ghost ghost) {
        // --- MODIFICATION ICI ---
        // On cible le VRAI point d'origine
        double originX = ghost.getOriginX();
        double originY = ghost.getOriginY();

        // Change la stratégie pour retourner à l'origine
        ghost.setMovementStrategy(new GoToOriginStrategy(originX, originY));
        // --- FIN MODIFICATION ---

        // Change le sprite pour "yeux seulement"
        // Nous n'avons pas de sprites "yeux", j'utilise "hurt/1" en statique.
        ISpriteStore spriteStore = ghost.getGame().getSpriteStore();
        Sprite sprite = spriteStore.getSprite("ghosts/hurt/1"); // Sprite statique
        ghost.setSprite(sprite);
    }
}
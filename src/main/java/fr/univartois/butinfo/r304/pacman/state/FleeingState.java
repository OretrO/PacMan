package fr.univartois.butinfo.r304.pacman.model.ghost.state;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.ghost.movement.GoToOriginStrategy;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

public class FleeingState implements IGhostState {

    @Override
    public void onCollisionWithPacMan(Ghost ghost, PacMan pacman) {
        // Ne fait rien, Pac-Man ne peut pas manger un fantôme déjà mangé
    }

    @Override
    public void onStep(Ghost ghost, long timeDelta) {
        // Vérifie si le fantôme est revenu à sa position d'origine
        // Note: 'getOriginX/Y' peut renvoyer 0 si le fantôme a été spawn aléatoirement.
        // Une meilleure approche serait de stocker une "maison" pour les fantômes.
        double originX = ghost.getGame().getWidth() / 2.0; // Point de respawn central
        double originY = ghost.getGame().getHeight() / 2.0;

        double dist = Math.hypot(ghost.getX() - originX, ghost.getY() - originY);

        // Si assez proche, redevient invulnérable
        if (dist < ghost.getGame().getSpriteStore().getSpriteSize()) {
            ghost.setState(new InvulnerableState());
        }
    }

    @Override
    public void onEnterState(Ghost ghost) {
        // Point de respawn central
        double originX = ghost.getGame().getWidth() / 2.0;
        double originY = ghost.getGame().getHeight() / 2.0;

        // Change la stratégie pour retourner à l'origine
        ghost.setMovementStrategy(new GoToOriginStrategy(originX, originY));

        // Change le sprite pour "yeux seulement"
        // Nous n'avons pas de sprites "yeux", j'utilise "hurt/1" en statique.
        ISpriteStore spriteStore = ghost.getGame().getSpriteStore();
        Sprite sprite = spriteStore.getSprite("ghosts/hurt/1"); // Sprite statique
        ghost.setSprite(sprite);
    }
}
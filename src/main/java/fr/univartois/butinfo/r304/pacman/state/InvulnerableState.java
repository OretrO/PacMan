package fr.univartois.butinfo.r304.pacman.state;

import java.util.List;
import java.util.stream.IntStream;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;


public class InvulnerableState implements IGhostState {

    @Override
    public void onCollisionWithPacMan(Ghost ghost, PacMan pacman) {
        // Ne faire perdre une vie que si Pac-Man n'est pas invincible
        if (!pacman.isInvincible()) {
            pacman.loseLife();
        }
    }

    @Override
    public void onStep(Ghost ghost, long timeDelta) {
        /*
         * Méthode volontairement vide : l'état invulnérable n'est pas temporisé,
         * le fantôme reste dans cet état jusqu'à ce qu'un événement externe
         * provoque un changement d'état.
         */
    }

    @Override
    public void onEnterState(Ghost ghost) {
        // Rétablit la stratégie de mouvement par défaut
        ghost.setMovementStrategy(ghost.getDefaultMovementStrategy());

        // Rétablit le sprite original
        ISpriteStore spriteStore = ghost.getGame().getSpriteStore();
        List<String> ids = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> "ghosts/" + ghost.getCouleur().getFolder() + "/" + i)
                .toList();
        Sprite sprite = spriteStore.getSprite(8, ids);
        ghost.setSprite(sprite);
    }
}
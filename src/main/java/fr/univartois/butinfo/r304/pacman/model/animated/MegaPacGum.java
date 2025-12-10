package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

public class MegaPacGum extends AbstractAnimated {

    public MegaPacGum(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        // La GameAnimation appelle animated.onCollisionWith(moving)
        // "other" est le PacMan (ou Ghost) qui vous a heurté.
        // Appelez la bonne méthode sur "other" en vous basant sur votre propre type ("this")
        other.onCollisionWithMegaPacGum(this);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        // Cette méthode est appelée par PacMan (via onCollisionWithMegaPacGum)
        // C'est ici qu'on met la logique du jeu
        if (isDestroyed()) return;

        // 1. Marquer la méga-gomme comme détruite
        setDestroyed(true);

        // 2. Rendre tous les fantômes vulnérables
        game.makeGhostsVulnerable();

        // 3. Informer le jeu qu'une gomme a été mangée (score, compteur)
        game.pacGumEaten(this);
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        /*
         * Les fantômes ne mangent pas les méga-gommes. Aucun traitement
         * nécessaire lorsque l'objet collisionné est un fantôme.
         */
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        /*
         * Aucune action lorsque deux gommes se rencontrent : elles sont
         * des éléments statiques du plateau et la logique de consommation
         * est gérée par PacMan.
         */
    }

    // Vous devez aussi implémenter la nouvelle méthode de l'interface :
    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        /*
         * Méthode volontairement vide : deux méga-gommes se traversent sans
         * interaction de jeu particulière.
         */
    }
}
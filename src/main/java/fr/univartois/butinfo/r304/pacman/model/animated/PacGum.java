package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

public class PacGum extends AbstractAnimated {

    public PacGum(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    public void onCreation() {
        /*
         * Méthode volontairement vide : les pac-gommes n'ont pas d'initialisation
         * spécifique lors de leur création. Le comportement par défaut est suffisant.
         */
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithPacGum(this);
    }

    @Override
    public void onDespawn() {
        /*
         * Méthode volontairement vide : une pac-gum ne possède pas de ressource
         * particulière à libérer lors du retrait de l'affichage.
         */
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        /*
         * Pas d'implémentation ici : la logique est gérée par
         * PacMan.onCollisionWithPacGum(...) via le double dispatch.
         */
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        /*
         * Les fantômes ne mangent pas les pac-gommes : aucune action requise.
         */
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        /*
         * Aucune logique lorsque deux pac-gommes se rencontrent.
         */
    }

    // NOUVELLE MÉTHODE REQUISE PAR L'INTERFACE
    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        /*
         * Une pac-gum n'a pas de comportement particulier lorsqu'elle entre
         * en collision avec une méga-pac-gum.
         */
    }

}
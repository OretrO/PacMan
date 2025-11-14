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
        // Par défaut, ne fait rien
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithPacGum(this);
    }

    @Override
    public void onDespawn() {
        // Par défaut, ne fait rien
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        // La collision est déjà gérée par PacMan.onCollisionWithPacGum()
        // grâce au double dispatch
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        // Le fantôme ne mange pas la gomme
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        // Ne fait rien
    }

    // NOUVELLE MÉTHODE REQUISE PAR L'INTERFACE
    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        // Une gomme ne fait rien si elle touche une méga-gomme
    }

}
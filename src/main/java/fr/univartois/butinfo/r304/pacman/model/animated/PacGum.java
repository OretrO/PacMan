package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.beans.binding.ObjectBinding;
import javafx.scene.image.Image;

public class PacGum extends AbstractAnimated {

    public PacGum(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    public ObjectBinding<Image> imageProperty() {
        return null;
    }

    @Override
    public void setDestroyed(boolean destroyed) {
        // Ne fait rien
    }

    @Override
    public boolean isDestroyed() {
        return false;
    }

    @Override
    public void onCreation() {
        game.addPacGum(this);

    }

    @Override
    public void onSpawn() {
        // Ne fait rien
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithPacGum(this);
    }

    @Override
    public void onDespawn() {
        game.removePacGum(this);
    }

    @Override
    public void onDestruction() {
        // Ne fait rien
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        if (!isDestroyed()) {
            setDestroyed(true);
            game.pacGumEaten(this); // Méthode à implémenter dans PacmanGame si elle n'existe pas
        }
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        // Ne fait rien
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        // Ne fait rien
    }
}
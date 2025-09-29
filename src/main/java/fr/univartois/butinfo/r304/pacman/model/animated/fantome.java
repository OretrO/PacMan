package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import javafx.beans.binding.ObjectBinding;
import javafx.scene.image.Image;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;

public class fantome extends AbstractAnimated{

    public enum CouleurFantome {
        ROUGE("rouge"), ROSE("rose"), BLEU("bleu"), ORANGE("orange");
        private final String nom;
        CouleurFantome(String nom) { this.nom = nom; }
        public String getNom() { return nom; }
    }

    private final CouleurFantome couleur;

    public fantome(PacmanGame game, double x, double y, CouleurFantome couleur) {
        super(game, x, y, new SpriteStore().getSprite("fantome-" + couleur.getNom()));
        this.couleur = couleur;
    }

    public CouleurFantome getCouleur() {
        return couleur;
    }

    @Override
    public ObjectBinding<Image> imageProperty() {
        return null;
    }

    @Override
    public void setDestroyed(boolean destroyed) {

    }

    @Override
    public boolean isDestroyed() {
        return true;
    }

    @Override
    public void onCreation() {

    }

    @Override
    public void onSpawn() {

    }

    @Override
    public void onCollisionWith(IAnimated other) {

    }

    @Override
    public void onDespawn() {

    }

    @Override
    public void onDestruction() {

    }
}

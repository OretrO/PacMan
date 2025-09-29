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

    // Attributs pour mémoriser la position d'origine
    private final double originX;
    private final double originY;
    private boolean destroyed = false;

    public fantome(PacmanGame game, double x, double y, CouleurFantome couleur) {
        super(game, x, y, new SpriteStore().getSprite("fantome-" + couleur.getNom()));
        this.couleur = couleur;
        this.originX = x;
        this.originY = y;
    }

    public CouleurFantome getCouleur() {
        return couleur;
    }

    public double getOriginX() {
        return originX;
    }

    public double getOriginY() {
        return originY;
    }

    public void resetToOrigin() {
        setX(originX);
        setY(originY);
    }

    @Override
    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }

    @Override
    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public void onCreation() {
        // Initialisation spécifique si besoin
    }

    @Override
    public void onSpawn() {
        // Actions à l'apparition sur la carte
    }

    @Override
    public boolean onStep(long timeDelta) {
        // Déplacement ou comportement spécifique du fantôme à chaque tick
        // Par défaut, on délègue au parent si besoin
        return false;
    }

    @Override
    public boolean isCollidingWith(IAnimated other) {
        // Utilise la méthode du parent ou une logique spécifique
        return super.getSprite().intersects(other.getSprite());
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        // Collision avec Pac-Man gérée ailleurs, rien à faire ici
    }

    @Override
    public void onDespawn() {
        // Nettoyage ou réinitialisation si besoin
    }

    @Override
    public void onDestruction() {
        // Actions à la destruction du fantôme
    }

    @Override
    public ObjectBinding<Image> imageProperty() {
        return super.imageProperty();
    }
}

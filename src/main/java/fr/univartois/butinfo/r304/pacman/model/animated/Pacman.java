package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.image.Image;

/**
 * La classe Pacman représente le joueur contrôlé dans le jeu.
 */
public class Pacman extends AbstractAnimated {

    /**
     * Le nombre de vies de Pac-Man.
     */
    private final IntegerProperty lives = new SimpleIntegerProperty(3);

    /**
     * Le score de Pac-Man.
     */
    private final IntegerProperty score = new SimpleIntegerProperty(0);

    /**
     * Crée une nouvelle instance de Pac-Man.
     *
     * @param game Le jeu dans lequel Pac-Man évolue.
     * @param xPosition La position initiale en X.
     * @param yPosition La position initiale en Y.
     * @param sprite L’image représentant Pac-Man.
     */
    public Pacman(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    /* ==========================
     * Gestion des vies et du score
     * ========================== */

    public void loseLife() {
        lives.set(lives.get() - 1);
        if (lives.get() <= 0) {
            game.playerIsDead();
        }
    }

    public void addScore(int points) {
        score.set(score.get() + points);
    }

    public IntegerProperty livesProperty() {
        return lives;
    }

    public IntegerProperty scoreProperty() {
        return score;
    }

    /* ==========================
     * Implémentations de IAnimated
     * ========================== */

    @Override
    public ObjectBinding<Image> imageProperty() {
        return null;
    }

    @Override
    public void setDestroyed(boolean destroyed) {

    }

    @Override
    public boolean isDestroyed() {
        return false;
    }

    @Override
    public void onCreation() {
        // Initialisation si besoin (par ex. vitesse de départ)
        this.setHorizontalSpeed(0);
        this.setVerticalSpeed(0);
    }

    @Override
    public void onSpawn() {
        // Peut être utilisé pour replacer Pac-Man au centre ou lancer une animation
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        // Gestion des collisions avec les autres entités
        if (other instanceof Ghost) {
            loseLife();
        } else if (other instanceof PacGum pacGomme) {
            pacGomme.consume();
            addScore(10);
        }
    }

    @Override
    public void onDespawn() {
        // Nettoyage si Pac-Man disparaît temporairement de la carte
    }

    @Override
    public void onDestruction() {
        // Nettoyage final si Pac-Man est retiré du jeu
    }
}
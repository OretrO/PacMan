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
public class PacMan extends AbstractAnimated {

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
     * @param sprite L'image représentant Pac-Man.
     */
    public PacMan(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    /* ==========================
     * Gestion des vies et du score
     * ========================== */

    /**
     * Fait perdre une vie à Pac-Man.
     */
    public void loseLife() {
        lives.set(lives.get() - 1);
        if (lives.get() <= 0) {
            game.playerIsDead();
        }
    }

    /**
     * Ajoute des points au score de Pac-Man.
     *
     * @param points Le nombre de points à ajouter.
     */
    public void addScore(int points) {
        score.set(score.get() + points);
    }

    /**
     * Donne la propriété du nombre de vies.
     *
     * @return La propriété du nombre de vies.
     */
    public IntegerProperty livesProperty() {
        return lives;
    }

    /**
     * Donne la propriété du score.
     *
     * @return La propriété du score.
     */
    public IntegerProperty scoreProperty() {
        return score;
    }

    /* ==========================
     * Implémentations de IAnimated
     * ========================== */

    @Override
    public ObjectBinding<Image> imageProperty() {
        // TODO: Retourner le binding approprié pour l'animation de Pac-Man
        return null;
    }

    @Override
    public void setDestroyed(boolean destroyed) {
        // Pac-Man n'est pas détruit de manière classique
    }

    @Override
    public boolean isDestroyed() {
        return false;
    }

    @Override
    public void onCreation() {
        // Initialisation de la vitesse de départ
        this.setHorizontalSpeed(0);
        this.setVerticalSpeed(0);
    }

    @Override
    public void onSpawn() {
        // Peut être utilisé pour replacer Pac-Man au centre ou lancer une animation
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        // Utilisation du pattern de double dispatch
        other.onCollisionWithPacMan(this);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacman) {
        // Pac-Man n'entre pas en collision avec lui-même
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        // Cette méthode est appelée quand un fantôme entre en collision avec Pac-Man
        loseLife();
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        // Cette méthode est appelée quand une pac-gomme entre en collision avec Pac-Man
        if (!pacGum.isDestroyed()) {
            pacGum.setDestroyed(true);
            addScore(10);
            game.pacGumEaten(pacGum);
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
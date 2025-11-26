package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Classe abstraite représentant un bonus que Pac-Man peut récupérer.
 * Utilise le patron Template Method pour définir le comportement général.
 */
public abstract class Bonus extends AbstractAnimated {

    /**
     * Durée par défaut d'un bonus (en millisecondes).
     * Durée de l'EFFET du bonus (pas sa durée de vie sur la carte).
     */
    protected static final long DEFAULT_DURATION = 5000; // 5 secondes

    /**
     * Crée un nouveau bonus.
     *
     * @param game Le jeu dans lequel le bonus évolue.
     * @param xPosition La position initiale en X.
     * @param yPosition La position initiale en Y.
     * @param sprite L'image représentant le bonus.
     */
    public Bonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    public void onCreation() {
        // Par défaut, ne fait rien
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        // Double dispatch
        other.onCollisionWithBonus(this);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        if (!isDestroyed()) {
            setDestroyed(true);
            applyEffect(pacMan);
        }
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        // Les fantômes ne récupèrent pas les bonus
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        // Ne fait rien
    }

    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        // Ne fait rien
    }

    @Override
    public void onCollisionWithBonus(Bonus bonus) {
        // Un bonus ne fait rien s'il touche un autre bonus
    }

    @Override
    public void onDespawn() {
        // Nettoyage si nécessaire
    }

    /**
     * Applique l'effet du bonus à Pac-Man.
     * Méthode abstraite à implémenter par les sous-classes (Template Method).
     * Package-private pour permettre à CompositeBonus d'y accéder.
     *
     * @param pacMan Le Pac-Man qui récupère le bonus.
     */
    protected abstract void applyEffect(PacMan pacMan);

    /**
     * Applique l'effet du bonus (méthode publique pour CompositeBonus).
     * @param pacMan Le Pac-Man qui récupère le bonus.
     */
    public final void applyEffectPublic(PacMan pacMan) {
        applyEffect(pacMan);
    }
}


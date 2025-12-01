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
     * Crée un nouveau bonus.
     *
     * @param game Le jeu dans lequel le bonus évolue.
     * @param xPosition La position initiale en X.
     * @param yPosition La position initiale en Y.
     * @param sprite L'image représentant le bonus.
     */
    protected Bonus(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
    }

    @Override
    public void onCreation() {
        /*
         * Méthode volontairement vide : les bonus n'ont pas d'initialisation
         * spécifique lors de leur création. Le comportement par défaut est suffisant.
         */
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
        /*
         * Les fantômes ne récupèrent pas les bonus : aucune action n'est
         * nécessaire lors d'une collision avec un fantôme.
         */
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        /*
         * Un bonus n'a pas de comportement particulier lorsqu'il entre
         * en collision avec une pac-gomme.
         */
    }

    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        /*
         * Un bonus n'a pas de comportement particulier lorsqu'il entre
         * en collision avec une méga-pac-gomme.
         */
    }

    @Override
    public void onCollisionWithBonus(Bonus bonus) {
        /*
         * Un bonus ne fait rien s'il touche un autre bonus : ils se
         * traversent sans interaction de jeu particulière.
         */
    }

    @Override
    public void onDespawn() {
        /*
         * Méthode volontairement vide : les bonus n'ont pas de ressources
         * particulières à libérer lors du retrait de l'affichage.
         */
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

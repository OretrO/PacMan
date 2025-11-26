package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Super bonus utilisant le patron Composite pour activer plusieurs bonus en même temps.
 * Permet de combiner les effets de plusieurs bonus.
 */
public class CompositeBonus extends Bonus {

    private final List<Bonus> bonuses;

    /**
     * Crée un super bonus composite.
     *
     * @param game Le jeu dans lequel le bonus évolue.
     * @param xPosition La position initiale en X.
     * @param yPosition La position initiale en Y.
     * @param sprite L'image représentant le bonus.
     * @param bonuses Les bonus à combiner.
     */
    public CompositeBonus(PacmanGame game, double xPosition, double yPosition,
                          Sprite sprite, Bonus... bonuses) {
        super(game, xPosition, yPosition, sprite);
        this.bonuses = new ArrayList<>(Arrays.asList(bonuses));
    }

    /**
     * Ajoute un bonus au composite.
     *
     * @param bonus Le bonus à ajouter.
     */
    public void addBonus(Bonus bonus) {
        bonuses.add(bonus);
    }

    /**
     * Retire un bonus du composite.
     *
     * @param bonus Le bonus à retirer.
     */
    public void removeBonus(Bonus bonus) {
        bonuses.remove(bonus);
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        System.out.println("Super Bonus activé ! " + bonuses.size() + " effets appliqués.");
        // Appliquer directement les effets sans vérifier si les bonus sont détruits
        // car ce sont des bonus "virtuels" utilisés uniquement pour leurs effets
        for (Bonus bonus : bonuses) {
            bonus.applyEffectPublic(pacMan);
        }
    }
}

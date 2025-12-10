package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui ouvre temporairement une porte dans le labyrinthe.
 * Note: Nécessite que les méthodes openDoor/closeDoor soient implémentées dans PacmanGame.
 */
public class DoorBonus extends Bonus {

    private static final long DOOR_DURATION = 10000; // 10 secondes

    private final int doorX;
    private final int doorY;
    private final boolean isPermanent;

    /**
     * Crée un bonus de porte.
     *
     * @param game Le jeu dans lequel le bonus évolue.
     * @param xPosition La position initiale en X.
     * @param yPosition La position initiale en Y.
     * @param sprite L'image représentant le bonus.
     * @param doorX Position X de la porte à ouvrir (en coordonnées de cellule).
     * @param doorY Position Y de la porte à ouvrir (en coordonnées de cellule).
     * @param isPermanent Si true, la porte reste ouverte définitivement.
     */
    public DoorBonus(PacmanGame game, double xPosition, double yPosition,
                     Sprite sprite, int doorX, int doorY, boolean isPermanent) {
        super(game, xPosition, yPosition, sprite);
        this.doorX = doorX;
        this.doorY = doorY;
        this.isPermanent = isPermanent;
    }

    @Override
    protected void applyEffect(PacMan pacMan) {
        System.out.println("Door Bonus activé ! Ouverture d'une porte en (" + doorX + ", " + doorY + ")");

        // Ouvrir la porte (les coordonnées sont déjà dans le bon ordre: column, row)
        game.openDoor(doorX, doorY);

        // Refermer après un délai si ce n'est pas permanent
        if (!isPermanent) {
            game.scheduleEffect(() -> {
                game.closeDoor(doorX, doorY);
                System.out.println("La porte se referme en (" + doorX + ", " + doorY + ")");
            }, DOOR_DURATION);
        }
    }
}

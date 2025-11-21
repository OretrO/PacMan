package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Bonus qui ouvre temporairement une porte dans le labyrinthe.
 * Note: Nécessite que les méthodes openDoor/closeDoor soient implémentées dans PacmanGame.
 */
public class DoorBonus extends Bonus {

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
        // TODO: Implémenter openDoor et closeDoor dans PacmanGame
        System.out.println("Door Bonus ! Devrait ouvrir une porte en (" + doorX + ", " + doorY + ")");

        // Pour l'instant, ce bonus ne fait rien car les méthodes ne sont pas disponibles
        // Décommenter quand openDoor/closeDoor seront implémentées :
        /*
        game.openDoor(doorX, doorY);

        if (!isPermanent) {
            game.scheduleEffect(() -> game.closeDoor(doorX, doorY), DEFAULT_DURATION);
        }
        */
    }
}

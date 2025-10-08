package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Représentation d'un fantôme.
 */
public class Ghost extends AbstractAnimated{

    public enum CouleurFantome {
        ROUGE("red"), ROSE("pink"), BLEU("blue"), ORANGE("orange");
        private final String folder;
        CouleurFantome(String folder) { this.folder = folder; }
        public String getFolder() { return folder; }
    }

    private final CouleurFantome couleur;
    private final double originX;
    private final double originY;
    private boolean destroyed = false;
    // Stratégie de déplacement du fantôme
    private GhostMovementStrategy movementStrategy;

    //Constructeur qui accepte une stratégie
    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur,
                 GhostMovementStrategy strategy) {
        super(game, x, y, createSpriteFor(game, couleur));
        this.couleur = couleur;
        this.movementStrategy = strategy;

        // vitesse initiale nulle
        setHorizontalSpeed(0);
        setVerticalSpeed(0);
    }

    public void setMovementStrategy(GhostMovementStrategy strategy) {
        this.movementStrategy = strategy;
    }

    {

        originX = getX();
        originY = getY();
    }

    private static final long CHANGE_INTERVAL_MS = 1000;
    private long elapsedSinceChange = 0;

    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur) {
        super(game, x, y, createSpriteFor(game, couleur));

        this.couleur = couleur;

        setHorizontalSpeed(0);
        setVerticalSpeed(0);
    }

    private static Sprite createSpriteFor(PacmanGame game, CouleurFantome couleur) {
        SpriteStore store = (SpriteStore) game.getSpriteStore();
        List<String> ids = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> "ghosts/" + couleur.getFolder() + "/" + i)
                .collect(Collectors.toList());
        return store.getSprite(8, ids);
    }

    @SuppressWarnings("unused")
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

    }

    @Override
    public void onSpawn() {
        elapsedSinceChange = 0;
    }


    @Override
    public boolean onStep(long delta) {

        elapsedSinceChange += delta;

        // Si le délai est écoulé, choisir une nouvelle direction
        if (elapsedSinceChange >= CHANGE_INTERVAL_MS) {
            movementStrategy.chooseDirection(this);
            elapsedSinceChange = 0;
        }


        boolean moved = super.onStep(delta);

        // Si le mouvement est bloqué, on choisit une nouvelle direction
        if (!moved) {
            movementStrategy.chooseDirection(this);
        }

        return moved;
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithGhost(this);
    }

    private void chooseRandomDirection() {
        boolean horizontal = PacmanGame.RANDOM.nextBoolean();
        double speed = PacmanGame.DEFAULT_SPEED * 0.8;
        int sign = PacmanGame.RANDOM.nextBoolean() ? 1 : -1;
        if (horizontal) {
            setHorizontalSpeed(sign * speed);
            setVerticalSpeed(0);
        } else {
            setVerticalSpeed(sign * speed);
            setHorizontalSpeed(0);
        }
    }

}

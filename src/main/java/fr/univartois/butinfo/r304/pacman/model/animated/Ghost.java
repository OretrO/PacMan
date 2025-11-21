/**
 * Ce logiciel est distribué à des fins éducatives.
 * Il est fourni "tel quel", sans garantie d'aucune sorte.
 * (c) 2022-2025 Romain Wallon - Université d'Artois.
 */

package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.state.InvulnerableState;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * La classe {@link Ghost} représente un fantôme dans le jeu.
 * Elle agit comme le "Contexte" pour le patron de conception État (State) et utilise
 * le patron Stratégie pour ses déplacements.
 */
public class Ghost extends AbstractAnimated {

    /**
     * Enumération représentant les différentes couleurs (et personnalités) des fantômes.
     */
    public enum CouleurFantome {
        ROUGE("red"), ROSE("pink"), BLEU("blue"), ORANGE("orange");
        private final String folder;
        CouleurFantome(String folder) { this.folder = folder; }
        public String getFolder() { return folder; }
    }

    private final CouleurFantome couleur;

    // Position d'origine pour le respawn (réapparition après avoir été mangé)
    private double originX;
    private double originY;

    private boolean destroyed = false;

    // Stratégie de déplacement actuelle du fantôme (Patron Stratégie)
    private GhostMovementStrategy movementStrategy;

    // Stratégie par défaut (stockée pour pouvoir y revenir après un état de peur)
    private final GhostMovementStrategy defaultMovementStrategy;

    // État actuel du fantôme (Patron État)
    private IGhostState currentState;

    // Variables de déplacement interne
    private int currentDirection = 0;
    private int desiredDirection = 0;
    private double targetX;
    private double targetY;
    private boolean isMovingToTarget = false;

    /**
     * Crée un nouveau fantôme avec une stratégie spécifique.
     *
     * @param game Le jeu.
     * @param x La position X initiale.
     * @param y La position Y initiale.
     * @param couleur La couleur du fantôme.
     * @param strategy La stratégie de mouvement initiale.
     */
    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur,
                 GhostMovementStrategy strategy) {
        super(game, x, y, createSpriteFor(game, couleur));
        this.couleur = couleur;
        this.defaultMovementStrategy = strategy;
        this.movementStrategy = strategy;
        this.targetX = x;
        this.targetY = y;

        // Vitesse initiale nulle
        setHorizontalSpeed(0);
        setVerticalSpeed(0);

        // On définit l'état initial (Invulnérable par défaut au début)
        this.currentState = new InvulnerableState();
    }

    /**
     * Constructeur simplifié (utilise une stratégie aléatoire par défaut).
     */
    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur) {
        this(game, x, y, couleur, new RandomMovementStrategy());
    }

    /**
     * Charge le sprite animé correspondant à la couleur du fantôme.
     */
    private static Sprite createSpriteFor(PacmanGame game, CouleurFantome couleur) {
        // TODO: Une fois le Singleton terminé par votre collègue, remplacez par SpriteStore.getInstance()
        SpriteStore store = (SpriteStore) game.getSpriteStore();
        List<String> ids = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> "ghosts/" + couleur.getFolder() + "/" + i)
                .collect(Collectors.toList());
        return store.getSprite(8, ids);
    }

    public CouleurFantome getCouleur() {
        return couleur;
    }

    /**
     * Définit la position d'origine (point de spawn).
     * Utilisé pour renvoyer le fantôme "à la maison" quand il est mangé.
     */
    public void setOrigin(double x, double y) {
        this.originX = x;
        this.originY = y;
    }

    public double getOriginX() { return originX; }
    public double getOriginY() { return originY; }

    public PacmanGame getGame() {
        return this.game;
    }

    public GhostMovementStrategy getDefaultMovementStrategy() {
        return this.defaultMovementStrategy;
    }

    public void setMovementStrategy(GhostMovementStrategy strategy) {
        this.movementStrategy = strategy;
    }

    /**
     * Change l'état du fantôme (Patron État).
     * Cette méthode déclenche la logique d'entrée (onEnterState) du nouvel état.
     *
     * @param newState Le nouvel état à appliquer.
     */
    public void setState(IGhostState newState) {
        this.currentState = newState;
        if (this.currentState != null) {
            this.currentState.onEnterState(this);
        }
    }

    public void resetToOrigin() {
        setX(originX);
        setY(originY);
        targetX = originX;
        targetY = originY;
        isMovingToTarget = false;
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
    public void onSpawn() {
        // Lors de l'apparition, on active l'état courant.
        if (this.currentState != null) {
            this.currentState.onEnterState(this);
        }
    }

    @Override
    public boolean onStep(long delta) {
        // 1. On laisse l'état gérer sa logique temporelle (ex: minuterie de vulnérabilité)
        if (currentState != null) {
            currentState.onStep(this, delta);
        }

        int spriteSize = game.getSpriteStore().getSpriteSize();

        // 2. Logique de déplacement
        if (!isMovingToTarget) {
            alignToGrid(spriteSize);

            // On demande à la stratégie (définie par l'état ou par défaut) de choisir une direction
            if (movementStrategy != null) {
                movementStrategy.chooseDirection(this);
            } else {
                chooseRandomDirection();
            }

            convertSpeedToDirection();

            // On essaie d'appliquer la direction choisie
            if (desiredDirection != 0 && canMove(desiredDirection, spriteSize)) {
                currentDirection = desiredDirection;
                startMovingInDirection(currentDirection, spriteSize);
            } else {
                // Si bloqué, on cherche une alternative
                tryAlternativeDirection(spriteSize);
            }
        }

        // 3. Animation fluide vers la case cible
        if (isMovingToTarget) {
            moveTowardsTarget(delta);
        }

        return true;
    }

    private void moveTowardsTarget(long delta) {
        double speed = Math.sqrt(horizontalSpeed * horizontalSpeed + verticalSpeed * verticalSpeed) * delta / 1000.0;
        double dx = targetX - xPosition.get();
        double dy = targetY - yPosition.get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= speed) {
            // Arrivé à destination
            xPosition.set(targetX);
            yPosition.set(targetY);
            isMovingToTarget = false;
        } else {
            // Avance vers la destination
            double ratio = speed / distance;
            xPosition.set(xPosition.get() + dx * ratio);
            yPosition.set(yPosition.get() + dy * ratio);
        }
    }

    private void alignToGrid(int spriteSize) {
        int gridX = (int) Math.round(xPosition.get() / spriteSize) * spriteSize;
        int gridY = (int) Math.round(yPosition.get() / spriteSize) * spriteSize;
        xPosition.set(gridX);
        yPosition.set(gridY);
        targetX = gridX;
        targetY = gridY;
    }

    private void convertSpeedToDirection() {
        if (Math.abs(horizontalSpeed) > Math.abs(verticalSpeed)) {
            desiredDirection = horizontalSpeed > 0 ? 4 : 3; // Droite ou Gauche
        } else if (Math.abs(verticalSpeed) > 0.1) {
            desiredDirection = verticalSpeed > 0 ? 2 : 1; // Bas ou Haut
        } else {
            desiredDirection = 0;
        }
    }

    private boolean canMove(int direction, int spriteSize) {
        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);
        int nextCellX = currentCellX;
        int nextCellY = currentCellY;

        switch (direction) {
            case 1: nextCellY--; break;
            case 2: nextCellY++; break;
            case 3: nextCellX--; break;
            case 4: nextCellX++; break;
        }

        if (nextCellX < 0 || nextCellX >= game.getWidth() / spriteSize ||
                nextCellY < 0 || nextCellY >= game.getHeight() / spriteSize) {
            return false;
        }
        Cell nextCell = game.getGameMap().getAt(nextCellY, nextCellX);
        return nextCell.getWall() == null;
    }

    private void startMovingInDirection(int direction, int spriteSize) {
        isMovingToTarget = true;
        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);

        double speed = PacmanGame.DEFAULT_SPEED * 0.8; // Vitesse standard des fantômes

        switch (direction) {
            case 1: // Haut
                targetX = currentCellX * spriteSize;
                targetY = (currentCellY - 1) * spriteSize;
                super.setHorizontalSpeed(0); super.setVerticalSpeed(-speed);
                break;
            case 2: // Bas
                targetX = currentCellX * spriteSize;
                targetY = (currentCellY + 1) * spriteSize;
                super.setHorizontalSpeed(0); super.setVerticalSpeed(speed);
                break;
            case 3: // Gauche
                targetX = (currentCellX - 1) * spriteSize;
                targetY = currentCellY * spriteSize;
                super.setHorizontalSpeed(-speed); super.setVerticalSpeed(0);
                break;
            case 4: // Droite
                targetX = (currentCellX + 1) * spriteSize;
                targetY = currentCellY * spriteSize;
                super.setHorizontalSpeed(speed); super.setVerticalSpeed(0);
                break;
        }
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithGhost(this);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        // Délègue la logique à l'état courant (Vulnérable, Dangereux, etc.)
        if (currentState != null) {
            currentState.onCollisionWithPacMan(this, pacMan);
        }
    }

    // Implémentations vides pour satisfaire l'interface IAnimated
    @Override public void onCollisionWithGhost(Ghost ghost) {}
    @Override public void onCollisionWithPacGum(PacGum pacGum) {}
    @Override public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {}
    @Override public void onCreation() {}
    @Override public void onDespawn() {}
    @Override public void onDestruction() {}

    private void chooseRandomDirection() {
        if (PacmanGame.RANDOM.nextBoolean()) {
            setHorizontalSpeed(PacmanGame.RANDOM.nextBoolean() ? 50 : -50);
            setVerticalSpeed(0);
        } else {
            setVerticalSpeed(PacmanGame.RANDOM.nextBoolean() ? 50 : -50);
            setHorizontalSpeed(0);
        }
    }

    private void tryAlternativeDirection(int spriteSize) {
        // Tente de trouver une direction valide au hasard pour se débloquer
        for(int i=0; i<10; i++) {
            int dir = PacmanGame.RANDOM.nextInt(4) + 1;
            if(canMove(dir, spriteSize)) {
                desiredDirection = dir;
                return;
            }
        }
    }
}
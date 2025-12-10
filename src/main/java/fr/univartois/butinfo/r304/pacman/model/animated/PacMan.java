package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * La classe Pacman représente le joueur contrôlé dans le jeu.
 */
public class PacMan extends AbstractAnimated {

    /**
     * Les vies de Pac-Man.
     */
    private final IntegerProperty lives = new SimpleIntegerProperty(3);

    /**
     * Temps d'invincibilité après avoir perdu une vie (en millisecondes).
     */
    private static final long INVINCIBILITY_DURATION = 2000; // 2 secondes

    /**
     * Temps restant d'invincibilité.
     */
    private long invincibilityTimer = 0;

    /**
     * Direction actuelle (0=aucune, 1=haut, 2=bas, 3=gauche, 4=droite)
     */
    private int currentDirection = 0;

    /**
     * Direction souhaitée par le joueur
     */
    private int desiredDirection = 0;

    /**
     * Position cible en X (pour le déplacement case par case)
     */
    private double targetX;

    /**
     * Position cible en Y (pour le déplacement case par case)
     */
    private double targetY;

    /**
     * Indique si Pac-Man est en train de se déplacer vers une case cible
     */
    private boolean isMovingToTarget = false;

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
        this.targetX = xPosition;
        this.targetY = yPosition;
    }

    /**
     * Définit la direction souhaitée par le joueur.
     * @param direction 1=haut, 2=bas, 3=gauche, 4=droite, 0=arrêt
     */
    public void setDesiredDirection(int direction) {
        this.desiredDirection = direction;
    }

    /* ==========================
     * Gestion des vies et du score
     * ========================== */

    /**
     * Fait perdre une vie à Pac-Man.
     */
    public void loseLife() {
        // Ne pas perdre de vie si déjà invincible
        if (invincibilityTimer > 0) {
            return;
        }

        lives.set(lives.get() - 1);

        // Activer l'invincibilité temporaire
        invincibilityTimer = INVINCIBILITY_DURATION;

        if (lives.get() <= 0) {
            game.playerIsDead();
        } else {
            // Repositionner Pac-Man au centre ou à sa position de départ
            // et arrêter son mouvement temporairement
            resetPosition();
        }
    }

    /**
     * Vérifie si Pac-Man est actuellement invincible.
     * @return true si Pac-Man est invincible, false sinon
     */
    public boolean isInvincible() {
        return invincibilityTimer > 0;
    }

    /**
     * Réinitialise la position de Pac-Man (appelé après avoir perdu une vie).
     */
    private void resetPosition() {
        // Arrêter le mouvement
        currentDirection = 0;
        desiredDirection = 0;
        setHorizontalSpeed(0);
        setVerticalSpeed(0);
        isMovingToTarget = false;

        // Le repositionnement sera géré par le spawn du jeu
        // Pour l'instant, on s'assure juste qu'il ne bouge plus
    }

    /**
     * Donne la propriété du nombre de vies.
     *
     * @return La propriété du nombre de vies.
     */
    public IntegerProperty livesProperty() {
        return lives;
    }

    /* ==========================
     * Implémentations de IAnimated
     * ========================== */

    @Override
    public void setDestroyed(boolean destroyed) {
        /*
         * Pac-Man n'est pas détruit de manière classique : cette méthode
         * est volontairement vide car la gestion des vies est différente.
         */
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
        /*
         * Méthode volontairement vide : peut être utilisé pour replacer
         * Pac-Man au centre ou lancer une animation si nécessaire.
         */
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
        // Délègue la gestion de la collision au fantôme (et à son état)
        ghost.onCollisionWithPacMan(this);
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        // Cette méthode est appelée quand une pac-gomme entre en collision avec Pac-Man
        if (!pacGum.isDestroyed()) {
            pacGum.setDestroyed(true);
            game.pacGumEaten(pacGum);
        }
    }

    /**
     * Gère la collision avec une MegaPacGum.
     * Cette méthode est appelée par `MegaPacGum.onCollisionWith(this)`.
     */
    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        if (!megaPacGum.isDestroyed()) {
            megaPacGum.setDestroyed(true);
            game.makeGhostsVulnerable(); // Déclenche la vulnérabilité
            game.pacGumEaten(megaPacGum); // Informe le jeu (score, compteur)
        }
    }

    @Override
    public void onCollisionWithBonus(Bonus bonus) {
        // Déléguer la gestion au bonus lui-même
        if (!bonus.isDestroyed()) {
            bonus.onCollisionWithPacMan(this);
        }
    }

    @Override
    public void onDespawn() {
        /*
         * Méthode volontairement vide : nettoyage si Pac-Man disparaît
         * temporairement de la carte.
         */
    }

    @Override
    public void onDestruction() {
        /*
         * Méthode volontairement vide : nettoyage final si Pac-Man est
         * retiré du jeu.
         */
    }

    @Override
    public boolean onStep(long delta) {
        int spriteSize = game.getSpriteStore().getSpriteSize();

        // Met à jour le minuteur d'invincibilité si actif
        if (invincibilityTimer > 0) {
            invincibilityTimer -= delta;
            // Si le temps d'invincibilité est écoulé, réactive les collisions normales
            if (invincibilityTimer <= 0) {
                invincibilityTimer = 0;
            }
        }

        // Aligner Pac-Man sur la grille s'il n'est pas déjà aligné
        if (!isMovingToTarget) {
            alignToGrid(spriteSize);

            // Essayer de prendre la direction souhaitée
            if (desiredDirection != 0 && canMove(desiredDirection, spriteSize)) {
                currentDirection = desiredDirection;
                startMovingInDirection(currentDirection, spriteSize);
            } else if (currentDirection != 0 && canMove(currentDirection, spriteSize)) {
                // Continuer dans la direction actuelle
                startMovingInDirection(currentDirection, spriteSize);
            } else {
                // Arrêt du mouvement - retourne false car Pac-Man ne peut pas bouger
                currentDirection = 0;
                super.setHorizontalSpeed(0);
                super.setVerticalSpeed(0);
                return false;
            }
        }

        // À ce stade, isMovingToTarget est forcément true
        // Déplacement vers la cible - utiliser les vitesses actuelles (qui peuvent être modifiées par les bonus)
        double currentSpeed = Math.max(Math.abs(getHorizontalSpeed()), Math.abs(getVerticalSpeed()));
        if (currentSpeed == 0) {
            currentSpeed = PacmanGame.DEFAULT_SPEED; // Sécurité
        }

        double speed = currentSpeed * delta / 1000.0;
        double dx = targetX - xPosition.get();
        double dy = targetY - yPosition.get();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= speed) {
            // Arrivé à la cible
            xPosition.set(targetX);
            yPosition.set(targetY);
            isMovingToTarget = false;
        } else {
            // Continuer vers la cible
            double ratio = speed / distance;
            xPosition.set(xPosition.get() + dx * ratio);
            yPosition.set(yPosition.get() + dy * ratio);
        }
        return true;
    }


    /**
     * Aligne Pac-Man sur la grille.
     * @param spriteSize La taille d'un sprite.
     */
    private void alignToGrid(int spriteSize) {
        int gridX = (int) Math.round(xPosition.get() / spriteSize) * spriteSize;
        int gridY = (int) Math.round(yPosition.get() / spriteSize) * spriteSize;
        xPosition.set(gridX);
        yPosition.set(gridY);
        targetX = gridX;
        targetY = gridY;
    }

    /**
     * Vérifie si Pac-Man peut se déplacer dans une direction donnée.
     * @param direction La direction (1=haut, 2=bas, 3=gauche, 4=droite).
     * @param spriteSize La taille d'un sprite.
     * @return true si le déplacement est possible, false sinon.
     */
    private boolean canMove(int direction, int spriteSize) {
        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);

        int nextCellX = currentCellX;
        int nextCellY = currentCellY;

        switch (direction) {
            case 1:
                nextCellY--;
                break; // Haut
            case 2:
                nextCellY++;
                break; // Bas
            case 3:
                nextCellX--;
                break; // Gauche
            case 4:
                nextCellX++;
                break; // Droite
            default:
                return false; // Direction invalide
        }

        // Vérifier les limites
        if (nextCellX < 0 || nextCellX >= game.getWidth() / spriteSize ||
                nextCellY < 0 || nextCellY >= game.getHeight() / spriteSize) {
            return false;
        }

        // Vérifier s'il y a un mur
        Cell nextCell = game.getGameMap().getAt(nextCellY, nextCellX);
        return nextCell.getWall() == null;
    }

    /**
     * Démarre le déplacement dans une direction donnée.
     * @param direction La direction (1=haut, 2=bas, 3=gauche, 4=droite).
     * @param spriteSize La taille d'un sprite.
     */
    private void startMovingInDirection(int direction, int spriteSize) {
        isMovingToTarget = true;

        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);

        // Obtenir la vitesse actuelle ou utiliser la vitesse par défaut
        double currentSpeed = Math.max(Math.abs(getHorizontalSpeed()), Math.abs(getVerticalSpeed()));
        if (currentSpeed == 0) {
            currentSpeed = PacmanGame.DEFAULT_SPEED;
        }

        switch (direction) {
            case 1: // Haut
                targetX = (double) currentCellX * spriteSize;
                targetY = (double) (currentCellY - 1) * spriteSize;
                super.setHorizontalSpeed(0);
                super.setVerticalSpeed(-currentSpeed);
                break;
            case 2: // Bas
                targetX = (double) currentCellX * spriteSize;
                targetY = (double) (currentCellY + 1) * spriteSize;
                super.setHorizontalSpeed(0);
                super.setVerticalSpeed(currentSpeed);
                break;
            case 3: // Gauche
                targetX = (double) (currentCellX - 1) * spriteSize;
                targetY = (double) currentCellY * spriteSize;
                super.setHorizontalSpeed(-currentSpeed);
                super.setVerticalSpeed(0);
                break;
            case 4: // Droite
                targetX = (double) (currentCellX + 1) * spriteSize;
                targetY = (double) currentCellY * spriteSize;
                super.setHorizontalSpeed(currentSpeed);
                super.setVerticalSpeed(0);
                break;
            default:
                // Direction invalide, ne rien faire
                isMovingToTarget = false;
                break;
        }
    }
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + lives.get();
        result = 31 * result + Long.hashCode(invincibilityTimer);
        result = 31 * result + currentDirection;
        result = 31 * result + desiredDirection;
        result = 31 * result + Double.hashCode(targetX);
        result = 31 * result + Double.hashCode(targetY);
        result = 31 * result + Boolean.hashCode(isMovingToTarget);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        PacMan other = (PacMan) obj;
        return this.lives.get() == other.lives.get()
                && this.invincibilityTimer == other.invincibilityTimer
                && this.currentDirection == other.currentDirection
                && this.desiredDirection == other.desiredDirection
                && Double.compare(this.targetX, other.targetX) == 0
                && Double.compare(this.targetY, other.targetY) == 0
                && this.isMovingToTarget == other.isMovingToTarget;
    }
}

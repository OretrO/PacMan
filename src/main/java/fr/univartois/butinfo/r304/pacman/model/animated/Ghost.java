package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.ghost.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.model.ghost.state.InvulnerableState;
import fr.univartois.butinfo.r304.pacman.state.FleeingState;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;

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

    // --- MODIFICATIONS ICI ---
    // Ils ne sont plus 'final' et ne sont plus initialisés ici.
    private double originX;
    private double originY;
    // --- FIN MODIFICATIONS ---

    private boolean destroyed = false;

    // Stratégie de déplacement du fantôme
    private GhostMovementStrategy movementStrategy;

    // Stratégie par défaut (stockée pour y revenir)
    private final GhostMovementStrategy defaultMovementStrategy;

    // État actuel du fantôme (Patron État)
    private IGhostState currentState;

    /**
     * Direction actuelle (0=aucune, 1=haut, 2=bas, 3=gauche, 4=droite)
     */
    private int currentDirection = 0;

    /**
     * Direction souhaitée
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
     * Indique si le fantôme est en train de se déplacer vers une case cible
     */
    private boolean isMovingToTarget = false;

    //Constructeur qui accepte une stratégie
    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur,
                 GhostMovementStrategy strategy) {
        super(game, x, y, createSpriteFor(game, couleur));
        this.couleur = couleur;
        this.defaultMovementStrategy = strategy; // Stocke la stratégie d'origine
        this.movementStrategy = strategy;        // Définit la stratégie actuelle
        this.targetX = x;
        this.targetY = y;

        // vitesse initiale nulle
        setHorizontalSpeed(0);
        setVerticalSpeed(0);

        // Définir l'état initial (ne pas appeler onEnterState ici)
        this.currentState = new InvulnerableState();
    }

    public void setMovementStrategy(GhostMovementStrategy strategy) {
        this.movementStrategy = strategy;
    }

    // --- MODIFICATION ICI ---
    // Le bloc d'initialisation a été supprimé.
    // {
    //    originX = getX();
    //    originY = getY();
    // }
    // --- FIN MODIFICATION ---


    private static final long CHANGE_INTERVAL_MS = 500; // Réduit pour plus de réactivité
    private long elapsedSinceChange = 0;

    public Ghost(PacmanGame game, double x, double y, CouleurFantome couleur) {
        super(game, x, y, createSpriteFor(game, couleur));

        this.couleur = couleur;
        this.targetX = x;
        this.targetY = y;

        // Comportement par défaut si aucune stratégie n'est fournie
        this.defaultMovementStrategy = new RandomMovementStrategy();
        this.movementStrategy = this.defaultMovementStrategy;

        setHorizontalSpeed(0);
        setVerticalSpeed(0);

        // Définir l'état initial
        this.currentState = new InvulnerableState();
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

    // --- NOUVELLE MÉTHODE ---
    /**
     * Définit la position d'origine (spawn) de ce fantôme.
     * @param x position x
     * @param y position y
     */
    public void setOrigin(double x, double y) {
        this.originX = x;
        this.originY = y;
    }
    // --- FIN NOUVELLE MÉTHODE ---

    public double getOriginX() {
        return originX;
    }

    public double getOriginY() {
        return originY;
    }

    /**
     * @return La partie de jeu associée.
     */
    public PacmanGame getGame() {
        return this.game;
    }

    /**
     * @return La stratégie de mouvement par défaut (chasse, embuscade...).
     */
    public GhostMovementStrategy getDefaultMovementStrategy() {
        return this.defaultMovementStrategy;
    }

    /**
     * Modifie l'état actuel du fantôme et exécute la logique d'entrée.
     * @param newState Le nouvel état.
     */
    public void setState(FleeingState newState) {
        this.currentState = newState;
        this.currentState.onEnterState(this);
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
        // Appliquer l'état initial lors du spawn
        if (this.currentState != null) {
            this.currentState.onEnterState(this);
        }
    }

    @Override
    public boolean onStep(long delta) {
        // L'état gère les timers (ex: vulnérabilité)
        if (currentState != null) {
            currentState.onStep(this, delta);
        }

        // --- Début du code de déplacement existant ---
        int spriteSize = game.getSpriteStore().getSpriteSize();

        elapsedSinceChange += delta;

        // Aligner le fantôme sur la grille s'il n'est pas déjà aligné
        if (!isMovingToTarget) {
            alignToGrid(spriteSize);

            // Demander une nouvelle direction à la stratégie à chaque case
            // (La stratégie est maintenant gérée par l'état)
            if (movementStrategy != null) {
                movementStrategy.chooseDirection(this);
            } else {
                chooseRandomDirection();
            }

            // Convertir les vitesses en direction souhaitée
            convertSpeedToDirection();

            // Essayer de prendre la direction souhaitée
            if (desiredDirection != 0 && canMove(desiredDirection, spriteSize)) {
                currentDirection = desiredDirection;
                startMovingInDirection(currentDirection, spriteSize);
            } else {
                // Si la direction souhaitée est bloquée, essayer les autres directions
                // en privilégiant celles qui se rapprochent de la direction souhaitée
                tryAlternativeDirection(spriteSize);
            }
        }

        // Déplacement vers la cible
        if (isMovingToTarget) {
            double speed = Math.sqrt(horizontalSpeed * horizontalSpeed + verticalSpeed * verticalSpeed) * delta / 1000.0;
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
        }

        return true;
    }

    /**
     * Aligne le fantôme sur la grille.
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
     * Convertit les vitesses en direction.
     */
    private void convertSpeedToDirection() {
        if (Math.abs(horizontalSpeed) > Math.abs(verticalSpeed)) {
            desiredDirection = horizontalSpeed > 0 ? 4 : 3; // Droite ou Gauche
        } else if (Math.abs(verticalSpeed) > 0.1) {
            desiredDirection = verticalSpeed > 0 ? 2 : 1; // Bas ou Haut
        } else {
            desiredDirection = 0;
        }
    }

    /**
     * Vérifie si le fantôme peut se déplacer dans une direction donnée.
     */
    private boolean canMove(int direction, int spriteSize) {
        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);

        int nextCellX = currentCellX;
        int nextCellY = currentCellY;

        switch (direction) {
            case 1: nextCellY--; break; // Haut
            case 2: nextCellY++; break; // Bas
            case 3: nextCellX--; break; // Gauche
            case 4: nextCellX++; break; // Droite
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
     */
    private void startMovingInDirection(int direction, int spriteSize) {
        isMovingToTarget = true;

        int currentCellX = (int) (xPosition.get() / spriteSize);
        int currentCellY = (int) (yPosition.get() / spriteSize);

        double speed = Math.sqrt(horizontalSpeed * horizontalSpeed + verticalSpeed * verticalSpeed);
        if (speed < 10) speed = PacmanGame.DEFAULT_SPEED * 0.8; // Vitesse par défaut pour les fantômes

        switch (direction) {
            case 1: // Haut
                targetX = currentCellX * spriteSize;
                targetY = (currentCellY - 1) * spriteSize;
                super.setHorizontalSpeed(0);
                super.setVerticalSpeed(-speed);
                break;
            case 2: // Bas
                targetX = currentCellX * spriteSize;
                targetY = (currentCellY + 1) * spriteSize;
                super.setHorizontalSpeed(0);
                super.setVerticalSpeed(speed);
                break;
            case 3: // Gauche
                targetX = (currentCellX - 1) * spriteSize;
                targetY = currentCellY * spriteSize;
                super.setHorizontalSpeed(-speed);
                super.setVerticalSpeed(0);
                break;
            case 4: // Droite
                targetX = (currentCellX + 1) * spriteSize;
                targetY = currentCellY * spriteSize;
                super.setHorizontalSpeed(speed);
                super.setVerticalSpeed(0);
                break;
        }
    }

    /**
     * Choisit une direction aléatoire valide quand le fantôme est bloqué.
     */
    private void chooseValidRandomDirection(int spriteSize) {
        List<Integer> validDirections = new java.util.ArrayList<>();
        for (int dir = 1; dir <= 4; dir++) {
            if (canMove(dir, spriteSize)) {
                validDirections.add(dir);
            }
        }

        if (!validDirections.isEmpty()) {
            int randomDir = validDirections.get(PacmanGame.RANDOM.nextInt(validDirections.size()));
            desiredDirection = randomDir;
            currentDirection = randomDir;
            startMovingInDirection(randomDir, spriteSize);
        } else {
            // Aucune direction valide : rester sur place
            currentDirection = 0;
            desiredDirection = 0;
            super.setHorizontalSpeed(0);
            super.setVerticalSpeed(0);
        }
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        other.onCollisionWithGhost(this);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) {
        // La logique est déléguée à l'état actuel
        if (currentState != null) {
            currentState.onCollisionWithPacMan(this, pacMan);
        }
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {

    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {

    }

    // NOUVELLE MÉTHODE REQUISE PAR L'INTERFACE
    @Override
    public void onCollisionWithMegaPacGum(MegaPacGum megaPacGum) {
        // Le fantôme ne fait rien s'il touche une méga-gomme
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

    /**
     * Essaie une direction alternative quand la direction souhaitée est bloquée.
     * Privilégie les directions qui se rapprochent de la direction souhaitée.
     */
    private void tryAlternativeDirection(int spriteSize) {
        // Liste des directions par ordre de priorité
        List<Integer> directions = new java.util.ArrayList<>();

        // Ajouter la direction souhaitée en premier
        if (desiredDirection != 0) {
            directions.add(desiredDirection);
        }

        // Ajouter les directions perpendiculaires (pour contourner l'obstacle)
        if (desiredDirection == 1 || desiredDirection == 2) {
            // Si on voulait aller en haut ou bas, essayer gauche et droite
            directions.add(3);
            directions.add(4);
        } else if (desiredDirection == 3 || desiredDirection == 4) {
            // Si on voulait aller à gauche ou droite, essayer haut et bas
            directions.add(1);
            directions.add(2);
        }

        // Ajouter la direction opposée en dernier recours
        int oppositeDirection = getOppositeDirection(currentDirection);
        if (oppositeDirection != 0 && !directions.contains(oppositeDirection)) {
            directions.add(oppositeDirection);
        }

        // Essayer chaque direction
        for (int dir : directions) {
            if (canMove(dir, spriteSize)) {
                currentDirection = dir;
                startMovingInDirection(dir, spriteSize);
                return;
            }
        }

        // Si aucune direction ne fonctionne, rester sur place
        currentDirection = 0;
        desiredDirection = 0;
        super.setHorizontalSpeed(0);
        super.setVerticalSpeed(0);
    }

    /**
     * Retourne la direction opposée.
     */
    private int getOppositeDirection(int direction) {
        switch (direction) {
            case 1: return 2; // Haut -> Bas
            case 2: return 1; // Bas -> Haut
            case 3: return 4; // Gauche -> Droite
            case 4: return 3; // Droite -> Gauche
            default: return 0;
        }
    }

}
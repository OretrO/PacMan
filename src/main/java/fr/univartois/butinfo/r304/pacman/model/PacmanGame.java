package fr.univartois.butinfo.r304.pacman.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.MegaPacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.factories.GameLevelFactory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level1Factory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level2Factory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level3Factory;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Wall;
import fr.univartois.butinfo.r304.pacman.state.VulnerableState;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.util.Duration;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 * Elle intègre la gestion des niveaux et le support complet pour les Bonus complexes
 * (Portes, Multiplicateurs, Effets temporaires).
 */
public final class PacmanGame {

    public static final Random RANDOM = new Random();
    public static final int DEFAULT_SPEED = 150;

    private final int width;
    private final int height;
    private final ISpriteStore spriteStore;

    private GameMap gameMap;
    private IAnimated player;

    private int nbGums = 0;

    // Multiplicateur de score (modifié par ScoreMultiplierBonus / Orange / Melon)
    private int scoreMultiplier = 1;

    private final IntegerProperty score = new SimpleIntegerProperty(0);

    private final List<IAnimated> movingObjects = new CopyOnWriteArrayList<>();
    private final List<IAnimated> animatedObjects = new CopyOnWriteArrayList<>();
    private final AnimationTimer animation = new GameAnimation(movingObjects, animatedObjects);

    // Timer pour le spawn aléatoire des fruits toutes les 20 secondes
    private final Timeline bonusTimer;

    private IPacmanController controller;

    // --- GESTION DES NIVEAUX ---
    private final Queue<GameLevelFactory> levels = new LinkedList<>();
    private GameLevelFactory currentLevelFactory;
    private int currentLevelNumber = 0;

    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;

        // Configuration du timer de bonus : toutes les 20 secondes, on tente un spawn
        this.bonusTimer = new Timeline(new KeyFrame(Duration.seconds(20), e -> {
            if (currentLevelFactory != null) {
                currentLevelFactory.spawnRandomBonus(this);
            }
        }));
        this.bonusTimer.setCycleCount(Animation.INDEFINITE);

        initLevels();
    }

    private void initLevels() {
        levels.clear();
        levels.add(new Level1Factory());
        levels.add(new Level2Factory());
        levels.add(new Level3Factory());
    }

    // Méthode pour le choix du niveau par l'utilisateur (F1, F2, F3)
    public void startSpecificLevel(int level) {
        stopMoving();
        levels.clear();
        switch (level) {
            case 1:
                currentLevelFactory = new Level1Factory();
                currentLevelNumber = 1;
                break;
            case 2:
                currentLevelFactory = new Level2Factory();
                currentLevelNumber = 2;
                break;
            case 3:
                currentLevelFactory = new Level3Factory();
                currentLevelNumber = 3;
                break;
            default:
                currentLevelFactory = new Level1Factory();
                currentLevelNumber = 1;
        }
        // On charge immédiatement le niveau choisi
        loadLevel(currentLevelFactory);
    }

    public void setController(IPacmanController controller) {
        this.controller = controller;
    }

    public ISpriteStore getSpriteStore() { return spriteStore; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void prepare() {
        if (currentLevelFactory == null) {
            nextLevel();
        } else {
            loadLevel(currentLevelFactory);
        }
    }

    private void loadLevel(GameLevelFactory factory) {
        this.gameMap = factory.createMap(width, height, spriteStore);
        controller.prepare(this.gameMap);
        createAnimated(factory);
        initStatistics();

        // On (re)lance le timer de bonus au début du niveau
        bonusTimer.playFromStart();
    }

    public void nextLevel() {
        if (!levels.isEmpty()) {
            currentLevelNumber++;
            currentLevelFactory = levels.poll();
            stopMoving();

            if (currentLevelNumber > 1) {
                controller.gameOver("NIVEAU " + currentLevelNumber);
            }
            loadLevel(currentLevelFactory);
        } else {
            gameOver("VICTOIRE FINALE !");
        }
    }

    public void start() {
        if (gameMap == null) prepare();
        animation.start();
        bonusTimer.play();
    }

    private void createAnimated(GameLevelFactory factory) {
        clearAnimated();
        this.nbGums = 0;
        this.scoreMultiplier = 1; // Reset du multiplicateur

        Sprite pacmanSprite = spriteStore.getSprite(8, List.of("pacman/open", "pacman/half-open", "pacman/closed"));
        player = new PacMan(this, 0, 0, pacmanSprite);
        spawnAnimated(player);

        List<Ghost> ghosts = factory.createGhosts(this);
        for (Ghost ghost : ghosts) {
            spawnAnimated(ghost);
        }

        factory.createBonuses(this, gameMap);
    }

    /**
     * Ajoute un bonus ou une gomme au jeu.
     */
    public void addBonus(IAnimated bonus) {
        addAnimated(bonus);
        // Seules les vraies gommes comptent pour la fin du niveau
        if (bonus instanceof PacGum || bonus instanceof MegaPacGum) {
            nbGums++;
        }
    }

    /**
     * Fait apparaitre un objet (bonus ou autre) sur une case vide aléatoire.
     */
    public void spawnAnimated(IAnimated animated) {
        List<Cell> spawnableCells = gameMap.getEmptyCells();
        if (!spawnableCells.isEmpty()) {
            Cell cell = spawnableCells.get(RANDOM.nextInt(spawnableCells.size()));
            double spawnX = cell.getColumn() * spriteStore.getSpriteSize();
            double spawnY = cell.getRow() * spriteStore.getSpriteSize();

            animated.setX(spawnX);
            animated.setY(spawnY);

            if (animated instanceof Ghost) {
                ((Ghost) animated).setOrigin(spawnX, spawnY);
            }

            addMoving(animated);
        }
    }

    // --- SUPPORT DES BONUS DE VOS COLLÈGUES ---

    /**
     * Requis par SlowGhostsBonus : Récupère la liste des fantômes.
     */
    public List<Ghost> getGhosts() {
        List<Ghost> ghosts = new ArrayList<>();
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ghosts.add((Ghost) animated);
            }
        }
        return ghosts;
    }

    /**
     * Requis par tous les bonus temporaires : Programme une action dans le futur.
     */
    public void scheduleEffect(Runnable action, long delayMs) {
        new Timeline(new KeyFrame(Duration.millis(delayMs), e -> action.run())).play();
    }

    /**
     * Requis par ScoreMultiplierBonus (Orange/Melon).
     */
    public void setScoreMultiplier(int multiplier) {
        this.scoreMultiplier = multiplier;
    }

    /**
     * Requis par DoorBonus (Clé) : Ouvre un mur.
     */
    public void openDoor(int x, int y) {
        if (gameMap.isOnMap(y, x)) {
            Cell cell = gameMap.getAt(y, x);
            if (cell.getWall() != null) {
                cell.setWall(null); // Retire le mur
                controller.updateCell(cell); // Met à jour la vue
            }
        }
    }

    /**
     * Requis par DoorBonus (Clé) : Ferme un mur.
     */
    public void closeDoor(int x, int y) {
        if (gameMap.isOnMap(y, x)) {
            Cell cell = gameMap.getAt(y, x);
            if (cell.getWall() == null) {
                cell.setWall(new Wall(spriteStore.getSprite("wall"))); // Remet le mur
                controller.updateCell(cell);
            }
        }
    }
    // ------------------------------------------

    private void initStatistics() {
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            pacman.livesProperty().set(3);
            controller.bindLife(pacman.livesProperty());
            controller.bindScore(this.score);
        }
        if (currentLevelNumber == 1) {
            this.score.set(0);
        }
    }

    public void moveUp() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(1); }
    public void moveDown() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(2); }
    public void moveLeft() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(3); }
    public void moveRight() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(4); }
    public void stopMoving() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(0); }

    public Cell getCellAt(int x, int y) {
        int row = y / spriteStore.getSpriteSize();
        int column = x / spriteStore.getSpriteSize();
        return gameMap.getAt(row, column);
    }

    public void addMoving(IAnimated object) {
        if (!movingObjects.contains(object)) movingObjects.add(object);
        addAnimated(object);
    }

    public void addAnimated(IAnimated object) {
        if (!animatedObjects.contains(object)) animatedObjects.add(object);
        controller.addAnimated(object);
        object.onSpawn();
    }

    public void removeAnimated(IAnimated object) {
        animatedObjects.remove(object);
        movingObjects.remove(object);
        object.onDespawn();
        object.onDestruction();
    }

    private void clearAnimated() {
        controller.reset();
        for (IAnimated animated : animatedObjects) {
            animated.onDespawn();
            animated.onDestruction();
        }
        animatedObjects.clear();
        movingObjects.clear();
    }

    public void pacGumEaten(IAnimated gum) {
        nbGums--;

        // Application du multiplicateur de score (Orange/Melon)
        if (gum instanceof MegaPacGum) addScore(50 * scoreMultiplier);
        else if (gum instanceof PacGum) addScore(10 * scoreMultiplier);

        removeAnimated(gum);

        if (nbGums <= 0) {
            animation.stop();
            bonusTimer.stop();
            nextLevel();
        }
    }

    public void addScore(int points) {
        this.score.set(this.score.get() + points);
    }

    public void makeGhostsVulnerable() {
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) ((Ghost) animated).setState(new VulnerableState());
        }
    }

    public void playerIsDead() {
        gameOver("VOUS AVEZ ÉTÉ TUÉ !");
    }

    private void gameOver(String message) {
        animation.stop();
        bonusTimer.stop();
        controller.gameOver(message);
    }

    public GameMap getGameMap() { return gameMap; }
    public IAnimated getPlayer() { return player; }
}
package fr.univartois.butinfo.r304.pacman.model;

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
import fr.univartois.butinfo.r304.pacman.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.state.VulnerableState;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.animation.AnimationTimer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 * Elle orchestre le changement de niveaux via le patron Fabrique Abstraite.
 */
public final class PacmanGame {

    public static final Random RANDOM = new Random();
    public static final int DEFAULT_SPEED = 150;

    private final int width;
    private final int height;
    private final ISpriteStore spriteStore;

    // Carte et Joueur gérés dynamiquement par les niveaux
    private GameMap gameMap;
    private IAnimated player;

    private int nbGums = 0;
    private final IntegerProperty score = new SimpleIntegerProperty(0);

    private final List<IAnimated> movingObjects = new CopyOnWriteArrayList<>();
    private final List<IAnimated> animatedObjects = new CopyOnWriteArrayList<>();
    private final AnimationTimer animation = new GameAnimation(movingObjects, animatedObjects);

    private IPacmanController controller;

    // --- GESTION DES NIVEAUX ---
    private final Queue<GameLevelFactory> levels = new LinkedList<>();
    private GameLevelFactory currentLevelFactory;
    private int currentLevelNumber = 0;

    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;

        // Initialisation des niveaux dans l'ordre
        initLevels();
    }

    private void initLevels() {
        // Ajoute les fabriques de niveaux dans la file
        levels.add(new Level1Factory()); // Niveau 1 (Map3)
        levels.add(new Level2Factory()); // Niveau 2 (Map2)
        levels.add(new Level3Factory()); // Niveau 3 (Map4)

        // NOTE: Si vous voulez un ordre aléatoire au lancement (pour respecter "map différente"),
        // vous pourriez utiliser Collections.shuffle((List<?>) levels); ici si levels était une Liste.
        // Mais la consigne demande une "difficulté progressive".
    }

    public void setController(IPacmanController controller) {
        this.controller = controller;
    }

    public ISpriteStore getSpriteStore() {
        return spriteStore;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /**
     * Prépare la partie. Si aucun niveau n'est chargé, lance le prochain.
     */
    public void prepare() {
        if (currentLevelFactory == null) {
            nextLevel();
        } else {
            // Recharge le même niveau (cas du restart après Game Over)
            loadLevel(currentLevelFactory);
        }
    }

    /**
     * Charge un niveau à partir de sa fabrique.
     */
    private void loadLevel(GameLevelFactory factory) {
        // 1. Création de la carte
        this.gameMap = factory.createMap(width, height, spriteStore);
        controller.prepare(this.gameMap);

        // 2. Création des entités (Pacman, Fantômes, Bonus)
        createAnimated(factory);

        // 3. Stats
        initStatistics();
    }

    /**
     * Passe au niveau suivant.
     */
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
        prepare();
        animation.start();
    }

    /**
     * Utilise la fabrique pour créer tous les objets du niveau.
     */
    private void createAnimated(GameLevelFactory factory) {
        clearAnimated();
        this.nbGums = 0;

        // Création de Pac-Man (toujours présent)
        Sprite pacmanSprite = spriteStore.getSprite(8, List.of(
                "pacman/open", "pacman/half-open", "pacman/closed"
        ));
        player = new PacMan(this, 0, 0, pacmanSprite);
        spawnAnimated(player);

        // Création des Fantômes via la fabrique
        List<Ghost> ghosts = factory.createGhosts(this);
        for (Ghost ghost : ghosts) {
            spawnAnimated(ghost);
        }

        // Création des Bonus via la fabrique (C'est ici que les gommes sont ajoutées !)
        factory.createBonuses(this, gameMap);
    }

    /**
     * Méthode utilitaire appelée par les fabriques pour ajouter un bonus.
     */
    public void addBonus(IAnimated bonus) {
        addAnimated(bonus);
        nbGums++;
    }

    private void initStatistics() {
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            controller.bindLife(pacman.livesProperty());
            controller.bindScore(this.score);
        }
        // Reset score uniquement au niveau 1
        if (currentLevelNumber == 1) {
            this.score.set(0);
        }
    }

    private void spawnAnimated(IAnimated animated) {
        List<Cell> spawnableCells = gameMap.getEmptyCells();
        if (!spawnableCells.isEmpty()) {
            // Spawn aléatoire sur une case vide
            Cell cell = spawnableCells.get(RANDOM.nextInt(spawnableCells.size()));
            double spawnX = cell.getColumn() * spriteStore.getSpriteSize();
            double spawnY = cell.getRow() * spriteStore.getSpriteSize();

            animated.setX(spawnX);
            animated.setY(spawnY);

            // Sauvegarde du point de spawn pour les fantômes (respawn)
            if (animated instanceof Ghost) {
                ((Ghost) animated).setOrigin(spawnX, spawnY);
            }

            addMoving(animated);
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

        if (gum instanceof MegaPacGum) addScore(50);
        else if (gum instanceof PacGum) addScore(10);

        removeAnimated(gum);

        // Si plus de gommes -> Niveau suivant
        if (nbGums <= 0) {
            animation.stop();
            nextLevel();
        }
    }

    public void addScore(int points) {
        this.score.set(this.score.get() + points);
    }

    public void makeGhostsVulnerable() {
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ((Ghost) animated).setState(new VulnerableState());
            }
        }
    }

    public void playerIsDead() {
        gameOver("VOUS AVEZ ÉTÉ TUÉ !");
    }

    private void gameOver(String message) {
        animation.stop();
        controller.gameOver(message);
    }

    public GameMap getGameMap() { return gameMap; }
    public IAnimated getPlayer() { return player; }
}